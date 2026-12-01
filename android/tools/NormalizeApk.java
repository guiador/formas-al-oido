import java.io.*;
import java.util.*;
import java.util.zip.*;

public final class NormalizeApk {
 public static void main(String[] args) throws Exception {
  File source = new File(args[0]), target = new File(args[1]);
  try (ZipFile in = new ZipFile(source); ZipOutputStream out = new ZipOutputStream(new FileOutputStream(target))) {
   Enumeration<? extends ZipEntry> entries = in.entries();
   byte[] buffer = new byte[8192];
   while (entries.hasMoreElements()) {
    ZipEntry entry = entries.nextElement();
    String name = entry.getName().replace('\\', '/');
    ByteArrayOutputStream data = new ByteArrayOutputStream();
    try (InputStream stream = in.getInputStream(entry)) {
     int n;
     while ((n = stream.read(buffer)) != -1) data.write(buffer, 0, n);
    }
    byte[] bytes = data.toByteArray();
    ZipEntry copy = new ZipEntry(name);
    if ("resources.arsc".equals(name)) {
     CRC32 crc = new CRC32();
     crc.update(bytes);
     copy.setMethod(ZipEntry.STORED);
     copy.setSize(bytes.length);
     copy.setCompressedSize(bytes.length);
     copy.setCrc(crc.getValue());
    } else {
     copy.setMethod(ZipEntry.DEFLATED);
    }
    out.putNextEntry(copy);
    out.write(bytes);
    out.closeEntry();
   }
  }
 }
}
