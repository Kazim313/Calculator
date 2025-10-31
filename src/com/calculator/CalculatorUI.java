package com.calculator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;

public class CalculatorUI extends JFrame implements ActionListener {

    private final JTextField display;
    private final DecimalFormat df = new DecimalFormat("#.##########");
    private StringBuilder currentInput = new StringBuilder();
    private double firstNum = 0;
    private String operator = "";
    private boolean isOperatorClicked = false;

    public CalculatorUI() {
        setTitle("CodeClause - Clean Calculator");
        setSize(400, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        // ===== Display =====
        display = new JTextField();
        display.setFont(new Font("Segoe UI", Font.BOLD, 30));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(new Color(245, 245, 245));
        display.setForeground(new Color(20, 20, 20));
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.setBackground(new Color(210, 230, 255));
        topPanel.add(display, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // ===== Buttons =====
        JPanel buttonPanel = new JPanel(new GridLayout(5, 4, 10, 10));
        buttonPanel.setBackground(new Color(230, 240, 250));
        String[] buttons = {
                "C", "√", "%", "/",
                "7", "8", "9", "*",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "0", ".", "^", "="
        };

        for (String text : buttons) {
            JButton btn = new JButton(text);
            styleButton(btn);
            btn.addActionListener(this);
            buttonPanel.add(btn);
        }

        add(buttonPanel, BorderLayout.CENTER);
        getContentPane().setBackground(new Color(210, 230, 255));
        setupKeyBindings();
        setVisible(true);
    }

    private void styleButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 250), 2, true));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        String t = btn.getText();

        // ✅ fixed regex: dash moved to start, removed double escaping
        if (t.matches("[-+*/^%√]")) {
            btn.setBackground(new Color(0, 123, 255));
            btn.setForeground(Color.WHITE);
        } else if (t.equals("=")) {
            btn.setBackground(new Color(40, 167, 69));
            btn.setForeground(Color.WHITE);
        } else if (t.equals("C")) {
            btn.setBackground(new Color(240, 240, 240));
            btn.setForeground(Color.BLACK);
        } else {
            btn.setBackground(Color.WHITE);
            btn.setForeground(Color.BLACK);
        }

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(btn.getBackground().darker());
                btn.setForeground(Color.WHITE);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                String t = btn.getText();
                if (t.equals("=")) {
                    btn.setBackground(new Color(40, 167, 69));
                } else if (t.matches("[-+*/^%√]")) {
                    btn.setBackground(new Color(0, 123, 255));
                } else if (t.equals("C")) {
                    btn.setBackground(new Color(240, 240, 240));
                    btn.setForeground(Color.BLACK);
                } else {
                    btn.setBackground(Color.WHITE);
                    btn.setForeground(Color.BLACK);
                }
            }
        });
    }

    private String formatNumber(double d) {
        if (Double.isNaN(d) || Double.isInfinite(d)) return "Error";
        return df.format(d);
    }

    private void setupKeyBindings() {
        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();

        for (char c = '0'; c <= '9'; c++) {
            String key = String.valueOf(c);
            im.put(KeyStroke.getKeyStroke("typed " + key), key);
            am.put(key, new AbstractAction() {
                public void actionPerformed(ActionEvent e) {
                    processCommand(key);
                }
            });
        }

        im.put(KeyStroke.getKeyStroke("typed ."), ".");
        am.put(".", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                processCommand(".");
            }
        });

        String[] ops = {"+", "-", "*", "/", "%", "^"};
        for (String op : ops) {
            im.put(KeyStroke.getKeyStroke("typed " + op), op);
            am.put(op, new AbstractAction() {
                public void actionPerformed(ActionEvent e) {
                    processCommand(op);
                }
            });
        }

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "equals");
        am.put("equals", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                processCommand("=");
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_C, 0), "C");
        am.put("C", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                processCommand("C");
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "sqrt");
        am.put("sqrt", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                processCommand("√");
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        processCommand(e.getActionCommand());
    }

    private void processCommand(String cmd) {
        if (cmd == null || cmd.isEmpty()) return;

        if (cmd.matches("[0-9\\.]")) {
            currentInput.append(cmd);
            display.setText(currentInput.toString());
        } else if (cmd.equals("√")) {
            if (currentInput.length() > 0) {
                double val = Double.parseDouble(currentInput.toString());
                display.setText(formatNumber(Math.sqrt(val)));
                currentInput = new StringBuilder(display.getText());
            }
        } 
        // ✅ fixed regex here too
        else if (cmd.matches("[-+*/^%√]")) {
            if (currentInput.length() > 0) {
                firstNum = Double.parseDouble(currentInput.toString());
                currentInput.setLength(0);
            } else if (!cmd.equals("√")) {
                return;
            }
            operator = cmd;
            isOperatorClicked = true;
        } else if (cmd.equals("C")) {
            currentInput.setLength(0);
            display.setText("");
            firstNum = 0;
            operator = "";
        } else if (cmd.equals("=")) {
            if (currentInput.length() == 0 && !operator.equals("√")) return;

            double secondNum = 0;
            if (!operator.equals("√") && currentInput.length() > 0)
                secondNum = Double.parseDouble(currentInput.toString());

            double result = 0;
            switch (operator) {
                case "+": result = firstNum + secondNum; break;
                case "-": result = firstNum - secondNum; break;
                case "*": result = firstNum * secondNum; break;
                case "/": result = (secondNum != 0) ? firstNum / secondNum : Double.NaN; break;
                case "^": result = Math.pow(firstNum, secondNum); break;
                case "%": result = firstNum * (secondNum / 100); break;
                case "√": result = Math.sqrt(firstNum); break;
                default: return;
            }

            String out = formatNumber(result);
            display.setText(out);
            currentInput = new StringBuilder(out);
            operator = "";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CalculatorUI::new);
    }
}
