package org.example.gui;

import org.example.businesslogic.SelectionPolicy;
import org.example.businesslogic.SimulationManager;

import javax.swing.*;
import java.awt.*;

public class SimulationFrame extends JFrame {
    private JTextField clientsF;
    private JTextField queuesF;
    private JTextField maxTimeF;
    private JTextField minArrF;
    private JTextField maxArrF;
    private JTextField minServF;
    private JTextField maxServF;
    private JComboBox<SelectionPolicy> policyBox;
    private JTextArea logArea;

    public SimulationFrame() {
        setTitle("Queues Management System");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(9, 2, 5, 5));
        // Add a little padding around the inputs so they don't touch the edges
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inputPanel.add(new JLabel("Number of clients (N):"));
        clientsF = new JTextField("4");
        inputPanel.add(clientsF);

        inputPanel.add(new JLabel("Number of queues (Q):"));
        queuesF = new JTextField("2");
        inputPanel.add(queuesF);

        inputPanel.add(new JLabel("Simulation interval (MAX):"));
        maxTimeF = new JTextField("60");
        inputPanel.add(maxTimeF);

        inputPanel.add(new JLabel("Min arrival time:"));
        minArrF = new JTextField("2");
        inputPanel.add(minArrF);

        inputPanel.add(new JLabel("Max arrival time:"));
        maxArrF = new JTextField("30");
        inputPanel.add(maxArrF);

        inputPanel.add(new JLabel("Min service time:"));
        minServF = new JTextField("2");
        inputPanel.add(minServF);

        inputPanel.add(new JLabel("Max service time:"));
        maxServF = new JTextField("4");
        inputPanel.add(maxServF);

        inputPanel.add(new JLabel("Selection policy:"));
        policyBox = new JComboBox<>(SelectionPolicy.values());
        policyBox.setSelectedItem(SelectionPolicy.SHORTEST_TIME); // Adjusted to match your image/code
        inputPanel.add(policyBox);

        JButton startBtn = new JButton("Start Simulation");
        inputPanel.add(new JLabel("")); // empty cell for alignment
        inputPanel.add(startBtn);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(logArea);

        // --- THE CHANGES ARE HERE ---
        // Wrap the input panel in a new panel with BorderLayout
        // This stops the GridLayout from stretching vertically down the whole screen
        JPanel leftWrapper = new JPanel(new BorderLayout());
        leftWrapper.add(inputPanel, BorderLayout.NORTH);

        // Add the wrapper to the WEST (left) and the text area to the CENTER (right)
        add(leftWrapper, BorderLayout.WEST);
        add(scroll, BorderLayout.CENTER);
        // ----------------------------

        startBtn.addActionListener(e -> startSimulation());
    }

    private void startSimulation() {
        logArea.setText("");
        try {
            int n = Integer.parseInt(clientsF.getText());
            int q = Integer.parseInt(queuesF.getText());
            int tMax = Integer.parseInt(maxTimeF.getText());
            int minArr = Integer.parseInt(minArrF.getText());
            int maxArr = Integer.parseInt(maxArrF.getText());
            int minServ = Integer.parseInt(minServF.getText());
            int maxServ = Integer.parseInt(maxServF.getText());

            SelectionPolicy policy = (SelectionPolicy) policyBox.getSelectedItem();

            SimulationManager sim = new SimulationManager(
                    this,
                    n,
                    q,
                    tMax,
                    minArr,
                    maxArr,
                    minServ,
                    maxServ,
                    policy
            );
            Thread t = new Thread(sim);
            t.start();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid integers.");
        }
    }

    public void updateLog(String text) {
        SwingUtilities.invokeLater(() -> logArea.append(text + "\n"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimulationFrame().setVisible(true));
    }
}