import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.Map;

/**
 * gpt 코드 입니다.
 */

public class VisualSimulator extends JFrame {
    private JTextField filenameField;
    private JTextField programNameField;
    private JTextField startAddressField;
    private JTextField endAddressField;
    private JTextField lengthField;
    private JTextField[] registerFields;
    private JTextField[] hexFields;
    private JTextField targetAddressField;
    private JTextArea instructionsArea;
    private JTextArea logArea;
    private JTextArea currentOpcodeArea;
    private JComboBox<String> programSelector;
    private SICXE_Simulator simulator;
    private ResourceManager manager;

    public VisualSimulator() {
        simulator = new SICXE_Simulator();
        manager = ResourceManager.getInstance();

        setTitle("SIC/XE Simulator");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Create GUI components
        filenameField = new JTextField(20);
        programNameField = new JTextField(10);
        startAddressField = new JTextField(10);
        endAddressField = new JTextField(10);
        lengthField = new JTextField(10);

        registerFields = new JTextField[9];
        hexFields = new JTextField[9];
        for (int i = 0; i < 9; i++) {
            registerFields[i] = new JTextField(10);
            hexFields[i] = new JTextField(10);
        }

        targetAddressField = new JTextField(10);
        instructionsArea = new JTextArea(10, 30);
        instructionsArea.setEditable(false);
        logArea = new JTextArea(5, 30);
        logArea.setEditable(false);
        currentOpcodeArea = new JTextArea(10, 20);
        currentOpcodeArea.setEditable(false);

        programSelector = new JComboBox<>();

        JButton loadButton = new JButton("Open");
        loadButton.addActionListener(new LoadButtonListener());

        JButton oneStepButton = new JButton("Execute (1 Step)");
        oneStepButton.addActionListener(new OneStepButtonListener());

        JButton allStepButton = new JButton("Execute (All)");
        allStepButton.addActionListener(new AllStepButtonListener());

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> System.exit(0));

        // Layout the components
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Filename:"));
        topPanel.add(filenameField);
        topPanel.add(loadButton);

        JPanel selectorPanel = new JPanel();
        selectorPanel.add(new JLabel("Select Program:"));
        selectorPanel.add(programSelector);

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new GridLayout(2, 4));
        headerPanel.add(new JLabel("Program name:"));
        headerPanel.add(programNameField);
        headerPanel.add(new JLabel("Start Address:"));
        headerPanel.add(startAddressField);
        headerPanel.add(new JLabel("Length of Program:"));
        headerPanel.add(lengthField);
        headerPanel.add(new JLabel("End Address:"));
        headerPanel.add(endAddressField);

        JPanel registerPanel = new JPanel();
        registerPanel.setLayout(new GridLayout(10, 3));
        String[] registerNames = {"A", "X", "L", "PC", "SW", "B", "S", "T", "F"};
        for (int i = 0; i < 9; i++) {
            JLabel label = new JLabel(registerNames[i]);
            label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            registerPanel.add(label);
            registerPanel.add(registerFields[i]);
            registerPanel.add(hexFields[i]);
        }

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BorderLayout());
        centerPanel.add(headerPanel, BorderLayout.NORTH);
        centerPanel.add(registerPanel, BorderLayout.CENTER);

        JPanel instructionPanel = new JPanel();
        instructionPanel.setLayout(new BorderLayout());
        instructionPanel.add(new JLabel("Instructions:"), BorderLayout.NORTH);
        instructionPanel.add(new JScrollPane(instructionsArea), BorderLayout.CENTER);
        instructionPanel.add(new JLabel("Target Address:"), BorderLayout.SOUTH);
        instructionPanel.add(targetAddressField, BorderLayout.SOUTH);

        JPanel currentOpcodePanel = new JPanel();
        currentOpcodePanel.setLayout(new BorderLayout());
        currentOpcodePanel.add(new JLabel("Current Opcode:"), BorderLayout.NORTH);
        currentOpcodePanel.add(new JScrollPane(currentOpcodeArea), BorderLayout.CENTER);

        JPanel logPanel = new JPanel();
        logPanel.setLayout(new BorderLayout());
        logPanel.add(new JLabel("Log:"), BorderLayout.NORTH);
        logPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(4, 1));
        bottomPanel.add(oneStepButton);
        bottomPanel.add(allStepButton);
        bottomPanel.add(closeButton);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(currentOpcodePanel, BorderLayout.CENTER);
        rightPanel.add(bottomPanel, BorderLayout.SOUTH);

        JPanel topContainerPanel = new JPanel(new BorderLayout());
        topContainerPanel.add(topPanel, BorderLayout.NORTH);
        topContainerPanel.add(selectorPanel, BorderLayout.SOUTH);

        add(topContainerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.WEST);
        add(instructionPanel, BorderLayout.CENTER);
        add(logPanel, BorderLayout.SOUTH);
        add(rightPanel, BorderLayout.EAST);

        // Initially display all instructions
        displayAllInstructions();
    }

    private class LoadButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser fileChooser = new JFileChooser();
            int returnValue = fileChooser.showOpenDialog(null);
            if (returnValue == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                filenameField.setText(selectedFile.getAbsolutePath());
                try {
                    simulator.load(selectedFile);
                    programSelector.removeAllItems();
                    for (String program : manager.Programaddress.keySet()) {
                        programSelector.addItem(program);
                    }
                    // Update program details
                    updateProgramDetails(manager.Programaddress.keySet().iterator().next());
                    // Display all instructions initially
                    displayAllInstructions();
                } catch (IOException ioException) {
                    ioException.printStackTrace();
                }
            }
        }
    }

    private class OneStepButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            ResourceManager.objc currentObjc = manager.objectcode.get(manager.register.getPC());
            if (currentObjc != null) {
                updateLog(currentObjc.toString());
            }
            SICXE_Simulator.oneStep();
            updateRegisters();
            updateCurrentOpcode();
        }
    }

    private class AllStepButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            while (manager.register.getPC() != -1) {
                ResourceManager.objc currentObjc = manager.objectcode.get(manager.register.getPC());
                if (currentObjc != null) {
                    updateLog(currentObjc.toString());
                }
                SICXE_Simulator.oneStep();
            }
            updateRegisters();
            updateCurrentOpcode();
        }
    }

    private void updateRegisters() {
        ResourceManager.Register reg = manager.register;
        registerFields[0].setText(String.valueOf(reg.getA()));
        hexFields[0].setText(Integer.toHexString(reg.getA()));
        registerFields[1].setText(String.valueOf(reg.getX()));
        hexFields[1].setText(Integer.toHexString(reg.getX()));
        registerFields[2].setText(String.valueOf(reg.getL()));
        hexFields[2].setText(Integer.toHexString(reg.getL()));
        registerFields[3].setText(String.valueOf(reg.getPC()));
        hexFields[3].setText(Integer.toHexString(reg.getPC()));
        registerFields[4].setText(String.valueOf(reg.getSW()));
        hexFields[4].setText(Integer.toHexString(reg.getSW()));
        registerFields[5].setText(String.valueOf(reg.getB()));
        hexFields[5].setText(Integer.toHexString(reg.getB()));
        registerFields[6].setText(String.valueOf(reg.getS()));
        hexFields[6].setText(Integer.toHexString(reg.getS()));
        registerFields[7].setText(String.valueOf(reg.getT()));
        hexFields[7].setText(Integer.toHexString(reg.getT()));
        registerFields[8].setText(String.valueOf(reg.getF()));
        hexFields[8].setText(Integer.toHexString(reg.getF()));
        targetAddressField.setText(String.valueOf(manager.memory[reg.getPC()]));

        updateProgramDetailsByAddress(reg.getPC());
    }

    private void updateProgramDetails(String programName) {
        programNameField.setText(programName);
        Integer startAddress = manager.Programaddress.get(programName);
        if (startAddress != null) {
            startAddressField.setText(startAddress.toString());
            int programLength = manager.estab.get(programName).getLength(); // Assuming length is available in estab
            lengthField.setText(String.valueOf(programLength));
            endAddressField.setText(String.valueOf(startAddress + programLength));
        }
    }

    private void updateProgramDetailsByAddress(int address) {
        for (Map.Entry<String, Integer> entry : manager.Programaddress.entrySet()) {
            String programName = entry.getKey();
            int startAddress = entry.getValue();
            int programLength = manager.estab.get(programName).getLength(); // Assuming length is available in estab

            if (address >= startAddress && address < startAddress + programLength) {
                programSelector.setSelectedItem(programName);
                programNameField.setText(programName);
                startAddressField.setText(String.valueOf(startAddress));
                lengthField.setText(String.valueOf(programLength));
                endAddressField.setText(String.valueOf(startAddress + programLength));
                break;
            }
        }
    }

    private void updateInstructionsForProgram(String programName) {
        // This method is now redundant since instructionsArea will always display all instructions
    }

    private void updateCurrentOpcode() {
        int pc = manager.register.getPC();
        ResourceManager.objc currentObjc = manager.objectcode.get(pc);
        if (currentObjc != null) {
            currentOpcodeArea.setText(currentObjc.toString());
        } else {
            currentOpcodeArea.setText("No opcode at current PC");
        }
    }

    private void displayAllInstructions() {
        StringBuilder sb = new StringBuilder();
        for (ResourceManager.objc obj : manager.objectcode.values()) {
            sb.append(obj.toString()).append("\n");
        }
        instructionsArea.setText(sb.toString());
    }

    private void updateLog(String logEntry) {
        logArea.append(logEntry + "\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new VisualSimulator().setVisible(true);
            }
        });
    }
}
