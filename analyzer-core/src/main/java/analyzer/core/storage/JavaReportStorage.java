package analyzer.core.storage;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;


public final class JavaReportStorage<R extends Serializable> implements ReportStorage<R> {
    @Override
    public void save(R report, Path path) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(path))) {
            out.writeObject(report);
        }
    }

    @Override
    public R load(Path path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path))) {
            Object object = in.readObject();
            if (!(object instanceof SavedReport<?>)) {
                throw new IOException("Файл не содержит объект SavedReport");
            }
            return (R) object;
        }
    }
}
