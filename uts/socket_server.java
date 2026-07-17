import java.awt.*;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import javax.swing.*;

public class socket_server extends JFrame {

    private JTextArea logArea;
    private JButton btnOpen;
    private File lastReceivedFile; // simpan file terakhir

    public socket_server() {
        setTitle("Server Socket - Penerima File");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        logArea = new JTextArea();
        logArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(logArea);

        // Tombol open file
        btnOpen = new JButton("Open File");
        btnOpen.setEnabled(false); // awalnya disable
        btnOpen.addActionListener(e -> openFile());

        add(scrollPane, BorderLayout.CENTER);
        add(btnOpen, BorderLayout.SOUTH);

        setVisible(true);

        new Thread(this::startServer).start();
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
        });
    }

    private void openFile() {
        try {
            if (lastReceivedFile != null) {
                Desktop.getDesktop().open(lastReceivedFile);
            }
        } catch (Exception e) {
            log("Gagal membuka file: " + e.getMessage());
        }
    }

    private void startServer() {
        try {
            ServerSocket ss = new ServerSocket(12349);
            log("Server berjalan di port 12349...");
            log("Menunggu koneksi...");

            while (true) {
                Socket s = ss.accept();
                log("Client terhubung: " + s.getInetAddress());

                handleClient(s);
            }

        } catch (Exception e) {
            log("Error server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleClient(Socket s) {
        new Thread(() -> {
            try {
                DataInputStream dis = new DataInputStream(s.getInputStream());

                log("Menerima nama file...");
                String namaFile = dis.readUTF();

                log("Nama file: " + namaFile);

                long ukuranFile = dis.readLong();
                log("Ukuran file: " + ukuranFile + " bytes");

                File file = new File("terima_" + namaFile);
                FileOutputStream fos = new FileOutputStream(file);

                byte[] buffer = new byte[1024];
                int bytesRead;
                long sisa = ukuranFile;

                log("Menerima isi file...");

                while (sisa > 0 && (bytesRead = dis.read(buffer, 0, (int)Math.min(buffer.length, sisa))) != -1) {
                    fos.write(buffer, 0, bytesRead);
                    sisa -= bytesRead;
                }

                log("File berhasil diterima: " + namaFile);

                // simpan file terakhir
                lastReceivedFile = file;

                // aktifkan tombol open
                btnOpen.setEnabled(true);

                fos.close();
                dis.close();
                s.close();

            } catch (Exception e) {
                log("Error client: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(socket_server::new);
    }
}
