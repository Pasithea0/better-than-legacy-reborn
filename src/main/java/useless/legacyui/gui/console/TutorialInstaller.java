package useless.legacyui.gui.console;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Installs the tutorial world the Create tab's "Play Tutorial" row starts: wipes the target save
 * folder and unpacks the bundled {@code tutorial_world.zip} into it.
 */
final class TutorialInstaller {
    private TutorialInstaller() {}

    static void deleteFolder(File file) {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteFolder(child);
            }
        }

        file.delete();
    }

    static void unpackTutorial(File folder) throws IOException {
        InputStream stream =
                TutorialInstaller.class.getResourceAsStream(
                        "/assets/legacyui/tutorial/tutorial_world.zip");
        if (stream == null) {
            throw new FileNotFoundException("tutorial_world.zip");
        } else {
            String root = folder.getCanonicalPath() + File.separator;

            ZipEntry entry;
            try (ZipInputStream zip = new ZipInputStream(stream)) {
                while ((entry = zip.getNextEntry()) != null) {
                    File target = new File(folder, entry.getName());
                    if (target.getCanonicalPath().startsWith(root)) {
                        if (entry.isDirectory()) {
                            target.mkdirs();
                        } else {
                            target.getParentFile().mkdirs();
                            Files.copy(zip, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        }
                    }
                }
            }
        }
    }
}
