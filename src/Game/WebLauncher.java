package Game;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Browser-only entry point (web/index.html). The page puts all images in /str/assets.zip;
 * unpack them once to the relative paths the game opens ("ImagePvZ/..."), then start normally.
 */
public class WebLauncher {
    public static void main(String[] args) throws Exception {
        try (ZipInputStream zip = new ZipInputStream(new FileInputStream("/str/assets.zip"))) {
            for (ZipEntry e; (e = zip.getNextEntry()) != null;) {
                if (e.isDirectory()) continue;
                File out = new File(e.getName());
                out.getParentFile().mkdirs();
                Files.copy(zip, out.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        WelcomingFrame.main(args);
    }
}
