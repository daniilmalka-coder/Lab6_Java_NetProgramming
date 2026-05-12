package task2;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Proxy;
import java.net.InetAddress;

public class ConferenceGUI extends JFrame {
    private JTextArea textArea;
    private JTextField textFieldMsg, textFieldAddr, textFieldPort, textFieldName;
    private JButton btnConnect, btnDisconnect, btnSend;
    private Messanger messanger = null;

    public ConferenceGUI() {
        setTitle("Чат конференції");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Панель налаштувань
        JPanel topPanel = new JPanel(new GridLayout(4, 2));
        topPanel.add(new JLabel("Група (IP):"));
        textFieldAddr = new JTextField("224.0.0.1");
        topPanel.add(textFieldAddr);
        topPanel.add(new JLabel("Порт:"));
        textFieldPort = new JTextField("12345");
        topPanel.add(textFieldPort);
        topPanel.add(new JLabel("Ім'я:"));
        textFieldName = new JTextField("User");
        topPanel.add(textFieldName);

        textFieldMsg = new JTextField();
        btnSend = new JButton("Надіслати");
        topPanel.add(textFieldMsg);
        topPanel.add(btnSend);
        add(topPanel, BorderLayout.NORTH);

        // Область чату
        textArea = new JTextArea();
        textArea.setEditable(false);
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // Панель кнопок
        JPanel bottomPanel = new JPanel();
        btnConnect = new JButton("З'єднати");
        btnDisconnect = new JButton("Роз'єднати");
        btnDisconnect.setEnabled(false);
        bottomPanel.add(btnConnect);
        bottomPanel.add(btnDisconnect);
        add(bottomPanel, BorderLayout.SOUTH);

        // Реалізація інтерфейсу для оновлення GUI
        class UITasksImpl implements UITasks {
            @Override
            public String getMessage() {
                String res = textFieldMsg.getText();
                textFieldMsg.setText("");
                return res;
            }
            @Override
            public void setText(String txt) {
                textArea.append(txt + "\n");
            }
        }

        // Обробка кнопок
        btnConnect.addActionListener(e -> {
            try {
                InetAddress addr = InetAddress.getByName(textFieldAddr.getText());
                int port = Integer.parseInt(textFieldPort.getText());
                String name = textFieldName.getText();

                // Створюємо динамічний проксі для безпечної роботи з GUI
                UITasks uiProxy = (UITasks) Proxy.newProxyInstance(
                        getClass().getClassLoader(),
                        new Class[]{UITasks.class},
                        new EDTInvocationHandler(new UITasksImpl())
                );

                messanger = new MessanderImpl(addr, port, name, uiProxy);
                messanger.start();

                btnConnect.setEnabled(false);
                btnDisconnect.setEnabled(true);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        btnDisconnect.addActionListener(e -> {
            if (messanger != null) {
                messanger.stop();
                btnConnect.setEnabled(true);
                btnDisconnect.setEnabled(false);
            }
        });

        btnSend.addActionListener(e -> {
            if (messanger != null) messanger.send();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ConferenceGUI().setVisible(true));
    }
}
