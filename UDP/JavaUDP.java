import java.awt.Robot;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.MulticastSocket;

/**
 *
 * @author luqmanaffandi
 */
public class JavaUDP {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        try {
            int port = 45678;
            InetAddress group = InetAddress.getByName("224.0.10.250");

            // Pakai MulticastSocket
            MulticastSocket socket = new MulticastSocket(port);

            // Join ke grup multicast
            socket.joinGroup(group);

            System.out.println("Listening multicast di 224.0.0.7:" + port);

            // Buat Robot sekali saja
            Robot robot = new Robot();

            while (true) {
                byte[] buffer = new byte[1024];
                DatagramPacket dp = new DatagramPacket(buffer, buffer.length);

                // Terima data multicast
                socket.receive(dp);

                String s = new String(dp.getData(), 0, dp.getLength()).trim();

                System.out.println("Dari " + dp.getAddress() + ":" + dp.getPort());
                System.out.println("Pesan: " + s);
                System.out.println("----------------------");

                // Parsing x,y
                String[] pisah = s.split(",");
                if (pisah.length == 2) {
                    int x = Integer.parseInt(pisah[0]);
                    int y = Integer.parseInt(pisah[1]);

                    // Gerakkan mouse
                    robot.mouseMove(x, y);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}