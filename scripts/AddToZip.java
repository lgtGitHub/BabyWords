import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class AddToZip {

    public static void main(String[] args) throws IOException {
        File apkIn = new File(args[0]);
        File add = new File(args[1]);
        String entryName = args[2];
        File apkOut = new File(args[3]);

        byte[] buf = new byte[65536];
        try (ZipFile zin = new ZipFile(apkIn);
             ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(apkOut)))) {
            Enumeration<? extends ZipEntry> entries = zin.entries();
            while (entries.hasMoreElements()) {
                ZipEntry src = entries.nextElement();
                ZipEntry dst = new ZipEntry(src.getName());
                if (src.getMethod() == ZipEntry.STORED) {
                    dst.setMethod(ZipEntry.STORED);
                    dst.setSize(src.getSize());
                    dst.setCrc(src.getCrc());
                }
                zos.putNextEntry(dst);
                try (InputStream is = zin.getInputStream(src)) {
                    int n;
                    while ((n = is.read(buf)) > 0) {
                        zos.write(buf, 0, n);
                    }
                }
                zos.closeEntry();
            }
            ZipEntry dex = new ZipEntry(entryName);
            dex.setMethod(ZipEntry.DEFLATED);
            dex.setTime(System.currentTimeMillis());
            zos.putNextEntry(dex);
            java.nio.file.Files.copy(add.toPath(), zos);
            zos.closeEntry();
        }
    }
}
