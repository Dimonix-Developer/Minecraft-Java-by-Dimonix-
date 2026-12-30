package dev.dimonix.minecraftjava;

import javax.swing.*;
import java.awt.*;

public final class Main {
    private static final Color BG = new Color(12, 17, 18);
    private static final Color GREEN = new Color(37, 130, 79);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Minecraft Java by Dimonix");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setSize(1000, 680);
            frame.setMinimumSize(new Dimension(720, 480));
            frame.setLocationRelativeTo(null);
            JPanel root = new JPanel(new GridBagLayout());
            root.setBackground(BG);
            frame.setContentPane(root);
            JLabel logo = new JLabel("DIMONIX");
            logo.setForeground(new Color(238, 255, 245));
            logo.setFont(new Font("Segoe UI", Font.BOLD, 54));
            JLabel subtitle = new JLabel("MINECRAFT JAVA BY DIMONIX");
            subtitle.setForeground(new Color(159, 222, 183));
            subtitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
            JLabel note = new JLabel("Independent desktop voxel sandbox project");
            note.setForeground(new Color(170, 185, 178));
            note.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            JPanel splash = new JPanel();
            splash.setOpaque(false);
            splash.setLayout(new BoxLayout(splash, BoxLayout.Y_AXIS));
            logo.setAlignmentX(Component.CENTER_ALIGNMENT);
            subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
            note.setAlignmentX(Component.CENTER_ALIGNMENT);
            splash.add(logo); splash.add(Box.createVerticalStrut(12));
            splash.add(subtitle); splash.add(Box.createVerticalStrut(18)); splash.add(note);
            root.add(splash);
            frame.setVisible(true);
            Timer timer = new Timer(1500, event -> beginActivation(frame));
            timer.setRepeats(false);
            timer.start();
        });
    }

    private static void beginActivation(JFrame frame) {
        int choice = JOptionPane.showConfirmDialog(frame,
                "Для входа в Minecraft Java by Dimonix используй Chatly ID.\n"
                + "Откроется Dimonix Store, где нужно подтвердить код с экрана игры.",
                "Chatly ID", JOptionPane.OK_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) { frame.dispose(); return; }

        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return DeviceAuthClient.signIn(frame);
            }
            @Override protected void done() {
                try {
                    String token = get();
                    if (ActivationClient.hasLicense(token, "java")) { showMenu(frame); return; }
                    String code = JOptionPane.showInputDialog(frame,
                            "Введи одноразовый код Java из раздела «Мои покупки» Dimonix Store:",
                            "Активация Minecraft Java", JOptionPane.PLAIN_MESSAGE);
                    if (code == null) { frame.dispose(); return; }
                    activateCode(frame, token, code);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, ex.getCause() == null ? ex.getMessage() : ex.getCause().getMessage(),
                            "Не удалось войти", JOptionPane.ERROR_MESSAGE);
                    frame.dispose();
                }
            }
        }.execute();
    }

    private static void activateCode(JFrame frame, String token, String code) {
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() throws Exception {
                return ActivationClient.activate(token, code, "java");
            }
            @Override protected void done() {
                try {
                    if (get()) showMenu(frame);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, ex.getCause() == null ? ex.getMessage() : ex.getCause().getMessage(),
                            "Активация не выполнена", JOptionPane.ERROR_MESSAGE);
                    beginActivation(frame);
                }
            }
        }.execute();
    }

    private static void showMenu(JFrame frame) {
        JPanel menu = new JPanel();
        menu.setBackground(BG);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("MINECRAFT JAVA");
        title.setForeground(new Color(240, 255, 245));
        title.setFont(new Font("Segoe UI", Font.BOLD, 34));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel by = new JLabel("BY DIMONIX");
        by.setForeground(new Color(120, 220, 155));
        by.setFont(new Font("Segoe UI", Font.BOLD, 18));
        by.setAlignmentX(Component.CENTER_ALIGNMENT);
        menu.add(Box.createVerticalGlue()); menu.add(title); menu.add(by);
        menu.add(Box.createVerticalStrut(34));
        addButton(menu, "PLAY", () -> JOptionPane.showMessageDialog(frame,
                "Voxel world, biomes, graphics and survival systems are the next implementation milestones.",
                "Play", JOptionPane.INFORMATION_MESSAGE));
        addButton(menu, "SETTINGS", () -> JOptionPane.showMessageDialog(frame,
                "Settings will be added in a later milestone.", "Settings", JOptionPane.INFORMATION_MESSAGE));
        addButton(menu, "ABOUT", () -> JOptionPane.showMessageDialog(frame,
                "Independent Dimonix project. Not affiliated with Mojang or Microsoft.",
                "About", JOptionPane.INFORMATION_MESSAGE));
        JLabel footer = new JLabel("Windows desktop edition • Java 21+");
        footer.setForeground(new Color(145, 165, 153));
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);
        menu.add(Box.createVerticalStrut(26)); menu.add(footer); menu.add(Box.createVerticalGlue());
        frame.setContentPane(menu);
        frame.revalidate(); frame.repaint();
    }

    private static void addButton(JPanel panel, String text, Runnable action) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(310, 54));
        button.setPreferredSize(new Dimension(310, 54));
        button.setFont(new Font("Segoe UI", Font.BOLD, 17));
        button.setForeground(Color.WHITE);
        button.setBackground(text.equals("PLAY") ? GREEN : new Color(35, 47, 42));
        button.setFocusPainted(false);
        button.addActionListener(event -> action.run());
        panel.add(button);
        panel.add(Box.createVerticalStrut(14));
    }
}
