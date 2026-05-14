import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SmartTrafficController extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    // Signal A Lights
    private Color redLightA = Color.RED;
    private Color yellowLightA = Color.GRAY;
    private Color greenLightA = Color.GRAY;

    // Signal B Lights
    private Color redLightB = Color.GRAY;
    private Color yellowLightB = Color.GRAY;
    private Color greenLightB = Color.GREEN;

    private Timer signalTimer;

    // State variables for Signal A
    private int stateA = 0; // 0 = red, 1 = yellow, 2 = green
    private int timeCounterA = 50;  // Default time for red light (50 seconds)

    // State variables for Signal B
    private int stateB = 2; // 0 = red, 1 = yellow, 2 = green
    private int timeCounterB = 60;  // Default time for green light (60 seconds)

    // Time durations
    private final int redDurationNormal = 50;     // Default red light duration (50 seconds)
    private final int yellowDuration = 10;         // Yellow light duration (10 seconds)
    private final int greenDurationNormal = 60;    // Default green light duration (60 seconds)
    private final int redDurationRush = 80;        // Rush hour red light duration (80 seconds)
    private final int greenDurationRush = 90;      // Rush hour green light duration (90 seconds)

    private boolean emergencyA = false;
    private boolean emergencyB = false;

    private JTextField transportsAField;
    private JTextField transportsBField;
    private JTextField emergencyField;
    private JComboBox<String> hourTypeComboBox;

    public SmartTrafficController() {
        signalTimer = new Timer(1000, this);  // Timer that updates every second
        signalTimer.start();                  // Start the timer

        // Create a new GUI for user input
        JFrame inputFrame = new JFrame("User Input");
        inputFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Create a panel for user input
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(4, 2));

        // Change the background color of the input panel to black
        inputPanel.setBackground(Color.BLACK);

        // Define the custom font
        Font customFont = new Font("Bradley Hand ITC", Font.BOLD, 14);

        // Create fields for user input with the custom font and white text
        JLabel labelA = new JLabel("Number of transports in Road A:");
        labelA.setForeground(Color.WHITE);
        labelA.setFont(customFont);
        inputPanel.add(labelA);

        transportsAField = new JTextField();
        inputPanel.add(transportsAField);

        JLabel labelB = new JLabel("Number of transports in Road B:");
        labelB.setForeground(Color.WHITE);
        labelB.setFont(customFont);
        inputPanel.add(labelB);

        transportsBField = new JTextField();
        inputPanel.add(transportsBField);

        JLabel emergencyLabel = new JLabel("Is there any emergency (A/B/No):");
        emergencyLabel.setForeground(Color.WHITE);
        emergencyLabel.setFont(customFont);
        inputPanel.add(emergencyLabel);

        emergencyField = new JTextField();
        inputPanel.add(emergencyField);

        // Add a combo box for selecting hour type
        JLabel hourTypeLabel = new JLabel("Select hour type (Rush/Normal):");
        hourTypeLabel.setForeground(Color.WHITE);
        hourTypeLabel.setFont(customFont);
        inputPanel.add(hourTypeLabel);

        String[] hourTypes = {"Rush Hour", "Normal Hour"};
        hourTypeComboBox = new JComboBox<>(hourTypes);
        hourTypeComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateSignalDurations();
            }
        });
        inputPanel.add(hourTypeComboBox);

        // Create a button to submit user input
        JButton submitButton = new JButton("Submit");
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Get user input
                int transportsA = Integer.parseInt(transportsAField.getText());
                int transportsB = Integer.parseInt(transportsBField.getText());
                String emergency = emergencyField.getText();

                // Emergency prioritization
                if (emergency.equalsIgnoreCase("A")) {
                    emergencyA = true;
                    emergencyB = false; // Ensure B isn't also considered in an emergency
                    stateA = 2; // Green light for road A
                    stateB = 0; // Red light for road B
                    timeCounterA = greenDurationNormal;
                    timeCounterB = redDurationNormal;
                } else if (emergency.equalsIgnoreCase("B")) {
                    emergencyB = true;
                    emergencyA = false; // Ensure A isn't also considered in an emergency
                    stateB = 2; // Green light for road B
                    stateA = 0; // Red light for road A
                    timeCounterB = greenDurationNormal;
                    timeCounterA = redDurationNormal;
                } else {
                    emergencyA = false;
                    emergencyB = false;

                    // Update traffic signals based on user input for transport counts
                    if (transportsA > 75 && transportsB <= 75) {
                        stateA = 2; // Green for A
                        stateB = 0; // Red for B
                        timeCounterA = greenDurationNormal;
                        timeCounterB = redDurationNormal;
                    } else if (transportsB > 75 && transportsA <= 75) {
                        stateB = 2; // Green for B
                        stateA = 0; // Red for A
                        timeCounterB = greenDurationNormal;
                        timeCounterA = redDurationNormal;
                    } else if (transportsA > 75 && transportsB > 75) {
                        // Prioritize the road with the higher transport count
                        if (transportsA > transportsB) {
                            stateA = 2; // Green for A
                            stateB = 0; // Red for B
                            timeCounterA = greenDurationNormal;
                            timeCounterB = redDurationNormal;
                        } else {
                            stateB = 2; // Green for B
                            stateA = 0; // Red for A
                            timeCounterB = greenDurationNormal;
                            timeCounterA = redDurationNormal;
                        }
                    }
                }
            }
        });

        // Add the input panel and submit button to the input frame
        inputFrame.add(inputPanel, BorderLayout.CENTER);
        inputFrame.add(submitButton, BorderLayout.SOUTH);

        // Change the background of the frame itself to black
        inputFrame.getContentPane().setBackground(Color.BLACK);

        // Set the size of the input frame
        inputFrame.setSize(350, 250);

        // Make the input frame visible
        inputFrame.setVisible(true);
    }

    private void updateSignalDurations() {
        String hourType = (String) hourTypeComboBox.getSelectedItem();
        if ("Rush Hour".equals(hourType)) {
            timeCounterA = redDurationRush;
            timeCounterB = greenDurationRush;
        } else {
            timeCounterA = redDurationNormal;
            timeCounterB = greenDurationNormal;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        setBackground(Color.BLACK); // Change background to black

        Font font = new Font("Bradley Hand ITC", Font.BOLD, 16);
        g.setFont(font); // Set the font for the graphics context

        // Shift down by 113 pixels (approximately 3 cm)
        int verticalShift = 83;

        g.setColor(Color.WHITE);
        g.drawRect(100, 30, 110, 50); // Box for Signal A
        g.drawString("Signal A", 120, 50);
        g.drawString("Time: " + timeCounterA, 120, 70);

        // Draw traffic signal lights for Signal A with a white ring around them
        g.drawOval(95, 45 + verticalShift, 110, 110);   // White ring for red light
        g.setColor(redLightA);
        g.fillOval(100, 50 + verticalShift, 100, 100);   // Red light

        g.setColor(Color.WHITE);
        g.drawOval(95, 155 + verticalShift, 110, 110);  // White ring for yellow light
        g.setColor(yellowLightA);
        g.fillOval(100, 160 + verticalShift, 100, 100);  // Yellow light

        g.setColor(Color.WHITE);
        g.drawOval(95, 265 + verticalShift, 110, 110);  // White ring for green light
        g.setColor(greenLightA);
        g.fillOval(100, 270 + verticalShift, 100, 100);  // Green light

        // Draw the white box and text for Signal B
        g.setColor(Color.WHITE);
        g.drawRect(300, 30, 110, 50); // Box for Signal B
        g.drawString("Signal B", 320, 50);
        g.drawString("Time: " + timeCounterB, 320, 70);

        // Draw traffic signal lights for Signal B with a white ring around them
        g.drawOval(295, 45 + verticalShift, 110, 110);   // White ring for red light
        g.setColor(redLightB);
        g.fillOval(300, 50 + verticalShift, 100, 100);   // Red light

        g.setColor(Color.WHITE);
        g.drawOval(295, 155 + verticalShift, 110, 110);  // White ring for yellow light
        g.setColor(yellowLightB);
        g.fillOval(300, 160 + verticalShift, 100, 100);  // Yellow light

        g.setColor(Color.WHITE);
        g.drawOval(295, 265 + verticalShift, 110, 110);  // White ring for green light
        g.setColor(greenLightB);
        g.fillOval(300, 270 + verticalShift, 100, 100);  // Green light
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Decrement the counters for both signals
        timeCounterA--;
        timeCounterB--;

        if (timeCounterA == 0) {
            // Rotate the state of Signal A
            if (stateA == 0) {
                stateA = 1;
                timeCounterA = yellowDuration;
            } else if (stateA == 1) {
                stateA = 2;
                timeCounterA = greenDurationNormal; // Set green time for Signal A by default
            } else {
                stateA = 0;
                timeCounterA = redDurationNormal;  // Set red time for Signal A by default
            }
        }

        if (timeCounterB == 0) {
            // Rotate the state of Signal B
            if (stateB == 0) {
                stateB = 1;
                timeCounterB = yellowDuration;
            } else if (stateB == 1) {
                stateB = 2;
                timeCounterB = greenDurationNormal; // Set green time for Signal B by default
            } else {
                stateB = 0;
                timeCounterB = redDurationNormal; // Set red time for Signal B by default
            }
        }

        // Update the colors of Signal A lights based on the current state
        redLightA = (stateA == 0) ? Color.RED : Color.GRAY;
        yellowLightA = (stateA == 1) ? Color.YELLOW : Color.GRAY;
        greenLightA = (stateA == 2) ? Color.GREEN : Color.GRAY;

        // Update the colors of Signal B lights based on the current state
        redLightB = (stateB == 0) ? Color.RED : Color.GRAY;
        yellowLightB = (stateB == 1) ? Color.YELLOW : Color.GRAY;
        greenLightB = (stateB == 2) ? Color.GREEN : Color.GRAY;

        // Repaint the panel to reflect updated signal states
        repaint();
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Traffic Signal Simulation");
        SmartTrafficController trafficController = new SmartTrafficController();

        // Set frame layout and add the traffic controller
        frame.setLayout(new BorderLayout());
        frame.add(trafficController, BorderLayout.CENTER);

        // Set frame size and make it visible
        frame.setSize(500, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}