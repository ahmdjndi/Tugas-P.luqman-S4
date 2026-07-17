import java.awt.MouseInfo;
import java.awt.Point;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.MulticastSocket;

/**
 *
 * @author luqmanaffandi
 */
public class Client {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        try {
            InetAddress group = InetAddress.getByName("224.0.10.250");
            int port = 45678;

            // pakai MulticastSocket
            MulticastSocket socket = new MulticastSocket();

            while (true) {
                Point point = MouseInfo.getPointerInfo().getLocation();

                int x = point.x;
                int y = point.y;

                String s = x + "," + y;
                byte[] buffer = s.getBytes();

                DatagramPacket packet = new DatagramPacket(
                        buffer, buffer.length, group, port);

                socket.send(packet);

                System.out.println("Kirim: " + s);

                Thread.sleep(500);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
