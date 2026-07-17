package ;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.*;

public class socket_server {
    public static void main(String[] args) {
        try {
            ServerSocket ss = new ServerSocket(12345);
            System.out.println("Server menunggu file...");

            while (true) {
                Socket s = ss.accept();
                System.out.println("Terhubung dari: " + s.getInetAddress());

                DataInputStream dis = new DataInputStream(s.getInputStream());

                String namaFile = dis.readUTF();
                long ukuranFile = dis.readLong();

                FileOutputStream fos = new FileOutputStream("terima_" + namaFile);

                byte[] buffer = new byte[1024];
                int bytesRead;
                long sisa = ukuranFile;

                while (sisa > 0 && (bytesRead = dis.read(buffer, 0, (int)Math.min(buffer.length, sisa))) != -1) {
                    fos.write(buffer, 0, bytesRead);
                    sisa -= bytesRead;
                }

                System.out.println("File diterima: " + namaFile);

                fos.close();
                dis.close();
                s.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}