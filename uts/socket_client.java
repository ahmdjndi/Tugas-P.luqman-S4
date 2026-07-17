import java.io.*;
import java.net.Socket;

public class socket_client {
    public static void main(String[] args) {
        String filePath = "gambar.jpg";

        String[] serverIPs = {
                "10.8.0.42", // server Junaidi
                "10.8.0.34", // server Afif
                "10.8.0.51"  // server Aris
        };

        int port = 12348;

        for (String ip : serverIPs) {
            kirimFile(ip, port, filePath);
        }
    }
    
    public static void kirimFile(String ip, int port, String filePath) {
        try {
            File file = new File(filePath);

            Socket socket = new Socket(ip, port);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            FileInputStream fis = new FileInputStream(file);

            dos.writeUTF(file.getName());
            dos.writeLong(file.length());

            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = fis.read(buffer)) != -1) {
                dos.write(buffer, 0, bytesRead);
            }

            dos.flush();

            System.out.println("File berhasil dikirim ke server: " + ip);

            fis.close();
            dos.close();
            socket.close();

        } catch (Exception e) {
            System.out.println("Gagal kirim ke server: " + ip);
            e.printStackTrace();
        }
    }
}