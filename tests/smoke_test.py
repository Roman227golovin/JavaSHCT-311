"""Run after `mvn clean package` from project root: python tests/smoke_test.py.
Uses actual Jackson from the Maven shaded jar, no substitutes.
"""
from pathlib import Path
import json
import subprocess
import tempfile
import sys

ROOT = Path(__file__).resolve().parents[1]
JAR = ROOT / 'analyzer-app/target/analyzer-app-1.0-SNAPSHOT.jar'
if not JAR.is_file():
    sys.exit('Build first: mvn clean package')


def run(args, data=b'', success=True):
    p = subprocess.run(['java', '-Dfile.encoding=UTF-8', '-Dstdout.encoding=UTF-8',
                        '-Dstderr.encoding=UTF-8', '-jar', str(JAR), *args],
                       input=data, capture_output=True, timeout=30, cwd=ROOT)
    assert (p.returncode == 0) == success, (args, p.returncode, p.stderr.decode('utf-8', errors='replace'))
    return p.stdout.decode('utf-8').replace('\r\n', '\n')


with tempfile.TemporaryDirectory() as tmp:
    temp = Path(tmp)
    for variant, analyses, sample in [('http', ['basic', 'performance'], 'http-input.txt'),
                                       ('sensors', ['basic', 'extended'], 'iot-input.txt')]:
        data = (ROOT / 'examples' / sample).read_bytes()
        for analysis in analyses:
            for fmt in ['standard', 'detailed']:
                stem = f'{variant}-{analysis}-{fmt}'
                j, s = temp / (stem + '.json'), temp / (stem + '.ser')
                text = run(['--analyzer', variant, '--analysis', analysis, '--report-format', fmt,
                            '--parse', '--json', str(j), '--report', str(s)], data)
                parsed = json.loads(j.read_text(encoding='utf-8'))
                assert (parsed['totalLines'], parsed['validLines'], parsed['invalidLines']) == (6, 6, 0)
                assert len(parsed['records']) == 6 and not parsed['invalidRecords']
                assert run(['--show-report', '--report', str(s)]).split('\n', 1)[1] == text
                if variant == 'sensors':
                    assert 'Среднее: 40.3' in text and 'Среднее: 896.0' in text
                    assert ('Медиана: 40.3' in text) == (analysis == 'extended')
                    assert ('ПОДРОБНЫЙ ОТЧЁТ' in text) == (fmt == 'detailed')
                    assert run(['--show-report', '--json', str(j), '--analysis', analysis,
                                '--report-format', fmt]) == text
                else:
                    assert f'Алгоритм анализа: {analysis}' in text
                    assert ('ПОДРОБНЫЙ ОТЧЁТ' in text) == (fmt == 'detailed')
                print('PASS', stem)
    # The previously requested PZ3 JSON presentation: show stored counters as-is.
    edited = temp / 'edited.json'
    data = json.loads((temp / 'sensors-basic-standard.json').read_text(encoding='utf-8'))
    data.update(totalLines=110, validLines=120, invalidLines=50)
    edited.write_text(json.dumps(data, ensure_ascii=False), encoding='utf-8')
    before = edited.read_bytes()
    text = run(['--show-report', '--json', str(edited)])
    for expected in ['Всего строк: 110', 'Корректных записей: 120', 'Некорректных строк: 50',
                     'Среднее: 40.3', 'Список invalidRecords пуст']:
        assert expected in text, expected
    assert edited.read_bytes() == before
    print('PASS JSON counters and read-only view')
    # Invalid and empty inputs, including actual JSON serialization of shared InvalidLine records.
    for variant, sample, counts in [('http', 'http-invalid-input.txt', (8, 6, 2)),
                                    ('sensors', 'iot-errors.txt', (5, 3, 2))]:
        j, s = temp / 'errors.json', temp / 'errors.ser'
        text = run(['--analyzer', variant, '--parse', '--json', str(j), '--report', str(s)],
                   (ROOT / 'examples' / sample).read_bytes())
        obj = json.loads(j.read_text(encoding='utf-8'))
        assert (obj['totalLines'], obj['validLines'], obj['invalidLines']) == counts
        assert len(obj['invalidRecords']) == counts[2]
        assert 'Строка ' in text
        if variant == 'sensors':
            assert run(['--show-report', '--json', str(j)]) == text
        assert 'Корректных записей: 0' in run(['--analyzer', variant, '--parse'])
        print('PASS invalid and empty', variant)
    for args in [['--parse', '--json', 'x.json'],
                 ['--show-report', '--json', 'x.json', '--report', 'x.ser'],
                 ['--analyzer', 'sensors', '--analysis', 'performance', '--parse'],
                 ['--analyzer', 'sensors', '--report-format', 'unknown', '--parse']]:
        run(args, success=False)
    print('PASS invalid CLI flags')
print('All integration tests passed.')
