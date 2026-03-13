import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

class CPUSchedulerGUI extends JFrame {
    private JTextField processIdField, burstTimeField, priorityField, arrivalTimeField;
    private JTextArea outputArea;
    private JPanel ganttChartPanel;
    private List<Process> processes;
    private JComboBox<String> algorithmComboBox;

    public CPUSchedulerGUI() {
        processes = new ArrayList<>();
        initializeUI();
    }

    private void initializeUI() {
        Font ft = new Font("Arial", Font.BOLD, 24);

        setTitle("Colorful CPU Scheduler");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Set up input panel
        JPanel inputPanel = new JPanel();
        inputPanel.setBackground(new Color(230, 240, 250)); // Light background
        inputPanel.setLayout(new GridLayout(7, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.BLUE, 2),
                "Process Input", TitledBorder.CENTER, TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16), Color.BLUE));

        processIdField = new JTextField();
        burstTimeField = new JTextField();
        priorityField = new JTextField();
        arrivalTimeField = new JTextField();

        JLabel l1 = new JLabel("Process ID:");
        JLabel l2 = new JLabel("Burst Time:");
        JLabel l3 = new JLabel("Priority (optional):");
        JLabel l4 = new JLabel("Arrival Time (optional):");
        JLabel l6 = new JLabel("Select Algorithm:");

        inputPanel.add(l1);
        inputPanel.add(processIdField);

        inputPanel.add(l2);
        inputPanel.add(burstTimeField);

        inputPanel.add(l3);
        inputPanel.add(priorityField);

        inputPanel.add(l4);
        inputPanel.add(arrivalTimeField);

        algorithmComboBox = new JComboBox<>(new String[]{"FCFS", "SJF", "SRTF", "Round Robin", "Preemptive Priority"});
        inputPanel.add(l6);
        inputPanel.add(algorithmComboBox);

        // Set font for labels
        l1.setFont(ft);
        l2.setFont(ft);
        l3.setFont(ft);
        l4.setFont(ft);
        l6.setFont(ft);

        Font fo = new Font("Arial", Font.BOLD, 20);
        JButton addButton = new JButton("Add Process");
        JButton scheduleButton = new JButton("Schedule");
        addButton.setFont(fo);
        scheduleButton.setFont(fo);

        inputPanel.add(addButton);
        inputPanel.add(scheduleButton);

        // Set up output area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 18));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GREEN, 2),
                "Scheduling Output", TitledBorder.CENTER, TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 18), Color.GREEN));

        // Gantt Chart panel
        ganttChartPanel = new JPanel();
        ganttChartPanel.setBackground(Color.WHITE);
        ganttChartPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        ganttChartPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.RED, 2),
                "Gantt Chart", TitledBorder.CENTER, TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 24), Color.RED));

        // Add panels to the main frame
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(ganttChartPanel, BorderLayout.SOUTH);

        // Event listeners for adding process and scheduling
        addButton.addActionListener(e -> addProcess());
        scheduleButton.addActionListener(e -> scheduleProcesses((String) algorithmComboBox.getSelectedItem()));
    }

    private void addProcess() {
        try {
            int pid = Integer.parseInt(processIdField.getText().trim());
            int burstTime = Integer.parseInt(burstTimeField.getText().trim());
            int priority = priorityField.getText().isEmpty() ? 0 : Integer.parseInt(priorityField.getText().trim());
            int arrivalTime = arrivalTimeField.getText().isEmpty() ? 0 : Integer.parseInt(arrivalTimeField.getText().trim());

            processes.add(new Process(pid, burstTime, priority, arrivalTime));
            outputArea.append("Process P" + pid + " added\n");

            // Clear fields after adding process
            processIdField.setText("");
            burstTimeField.setText("");
            priorityField.setText("");
            arrivalTimeField.setText("");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numerical values.");
        }
    }

    private void scheduleProcesses(String algorithm) {
        if (processes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add processes before scheduling.");
            return;
        }
        Scheduler scheduler = new Scheduler();

        switch (algorithm) {
            case "FCFS":
                scheduler.fcfs(processes);
                break;
            case "SJF":
                scheduler.sjf(processes);
                break;
            case "SRTF":
                scheduler.srtf(processes);
                break;

            case "Round Robin":
                try {
                    String input = JOptionPane.showInputDialog(this, "Enter the time quantum:");
                    if (input != null && !input.trim().isEmpty()) {
                        int quantum = Integer.parseInt(input.trim());
                        scheduler.roundRobin(processes, quantum);
                    } else {
                        JOptionPane.showMessageDialog(this, "Please enter a valid quantum time.");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid number for quantum time.");
                    return;
                }
                break;
case "Preemptive Priority":
                scheduler.preemptivePriorityScheduling(processes);
                break;
            default:
                JOptionPane.showMessageDialog(this, "Invalid scheduling algorithm selected.");
                return;
        }
        displayResults();
    }

    private void displayResults() {
        Scheduler scheduler = new Scheduler();
        double[] averages = scheduler.calculateAverageTimes(processes);
        StringBuilder sb = new StringBuilder();
        sb.append("Process\tCompletion Time\tWaiting Time\tTurnaround Time\n");
        for (Process p : processes) {
            sb.append(p.pid).append("\t").append(p.completionTime).append("\t\t").append(p.waitingTime).append("\t\t").append(p.turnAroundTime).append("\n");
        }
        sb.append("Average Waiting Time: ").append(averages[0]).append("\n");
        sb.append("Average Turnaround Time: ").append(averages[1]).append("\n");

        outputArea.setText(sb.toString());
        createColorfulGanttChart();
    }

    // Method to create a colorful Gantt chart
    private void createColorfulGanttChart() {
        ganttChartPanel.removeAll();
        Random rand = new Random();

        for (Process p : processes) {
            JLabel ganttLabel = new JLabel("P" + p.pid);
            ganttLabel.setPreferredSize(new Dimension(p.burstTime * 10, 30)); // Burst time determines label width
            ganttLabel.setOpaque(true);

            // Set random colors for each process
            ganttLabel.setBackground(new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256)));
            ganttLabel.setForeground(Color.WHITE);
            ganttLabel.setHorizontalAlignment(JLabel.CENTER);
            ganttLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

            ganttChartPanel.add(ganttLabel);
        }
        ganttChartPanel.revalidate();
        ganttChartPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CPUSchedulerGUI gui = new CPUSchedulerGUI();
            gui.setVisible(true);
        });
    }
}

class Process {
    int pid;
    int burstTime;
    int priority;
    int arrivalTime;
    int waitingTime;
    int turnAroundTime;
    int completionTime;
    int remainingTime; // Remaining time for execution
    boolean isCompleted;

    public Process(int pid, int burstTime, int priority, int arrivalTime) {
        this.pid = pid;
        this.burstTime = burstTime;
        this.priority = priority;
        this.arrivalTime = arrivalTime;
        this.remainingTime = burstTime;
        this.isCompleted = false;
    }
}

class Scheduler {

    // FCFS scheduling method
    public void fcfs(List<Process> processes) {
        processes.sort(Comparator.comparingInt(p -> p.arrivalTime)); // Sort based on arrival time
        int currentTime = 0;

        for (Process p : processes) {
            currentTime = Math.max(currentTime, p.arrivalTime); // If idle, jump to the next process arrival time
            p.completionTime = currentTime + p.burstTime;
            p.turnAroundTime = p.completionTime - p.arrivalTime;
            p.waitingTime = p.turnAroundTime - p.burstTime;
            currentTime = p.completionTime;
        }
    }

    // SJF scheduling method
        public void sjf(List<Process> processes) {
    int currentTime = 0;
    List<Process> availableProcesses = new ArrayList<>();
    List<Process> completedProcesses = new ArrayList<>();
    
    // Sort the processes by arrival time first
    processes.sort(Comparator.comparingInt(p -> p.arrivalTime));

    while (completedProcesses.size() < processes.size()) {
        // Add all processes that have arrived by the current time to the availableProcesses list
        for (Process p : processes) {
            if (p.arrivalTime <= currentTime && !availableProcesses.contains(p) && !p.isCompleted) {
                availableProcesses.add(p);
            }
        }

        // If no process is available, increase the currentTime to the next process arrival
        if (availableProcesses.isEmpty()) {
            currentTime = processes.stream()
                    .filter(p -> !p.isCompleted)
                    .min(Comparator.comparingInt(p -> p.arrivalTime))
                    .get().arrivalTime;
            continue;
        }

        // Sort available processes by burst time (shortest job first)
        availableProcesses.sort(Comparator.comparingInt(p -> p.burstTime));

        // Pick the process with the shortest burst time
        Process currentProcess = availableProcesses.get(0);

        // Calculate completion, turnaround, and waiting times
        currentProcess.completionTime = currentTime + currentProcess.burstTime;
        currentProcess.turnAroundTime = currentProcess.completionTime - currentProcess.arrivalTime;
        currentProcess.waitingTime = currentProcess.turnAroundTime - currentProcess.burstTime;
        currentProcess.isCompleted = true;

        // Move to the next time slot
        currentTime = currentProcess.completionTime;

        // Remove the completed process from availableProcesses and add to completedProcesses
        availableProcesses.remove(currentProcess);
        completedProcesses.add(currentProcess);
    }
}



    // SRTF scheduling method (to be implemented)
    public void srtf(List<Process> processes) {
    int currentTime = 0;
    int completedProcesses = 0;
    int totalProcesses = processes.size();
    boolean[] isCompleted = new boolean[totalProcesses];
    int[] remainingBurstTimes = new int[totalProcesses];

    // Initialize remaining burst times
    for (int i = 0; i < totalProcesses; i++) {
        remainingBurstTimes[i] = processes.get(i).burstTime;
    }

    while (completedProcesses < totalProcesses) {
        // Find the process with the smallest remaining time that has arrived
        int idx = -1;
        int minRemainingTime = Integer.MAX_VALUE;

        for (int i = 0; i < totalProcesses; i++) {
            if (!isCompleted[i] && processes.get(i).arrivalTime <= currentTime) {
                // Check if this process has the smallest remaining time
                if (remainingBurstTimes[i] < minRemainingTime) {
                    minRemainingTime = remainingBurstTimes[i];
                    idx = i;
                }
            }
        }

        // If no process is available, increment time
        if (idx == -1) {
            currentTime++;
            continue;
        }

        // Execute the selected process for 1 time unit
        remainingBurstTimes[idx]--;
        currentTime++;

        // If the process is completed
        if (remainingBurstTimes[idx] == 0) {
            processes.get(idx).completionTime = currentTime;
            processes.get(idx).turnAroundTime = processes.get(idx).completionTime - processes.get(idx).arrivalTime;
            processes.get(idx).waitingTime = processes.get(idx).turnAroundTime - processes.get(idx).burstTime;
            isCompleted[idx] = true;
            completedProcesses++;
        }
    }
}
public void preemptivePriorityScheduling(List<Process> processes) {
        int n = processes.size();
        int currentTime = 0, completed = 0;
        int totalTurnAroundTime = 0, totalWaitingTime = 0;
        
        // Sort processes by arrival time
        processes.sort(Comparator.comparingInt(p -> p.arrivalTime));

        while (completed != n) {
            int idx = -1;
            int highestPriority = Integer.MAX_VALUE;
            
            // Find the process with the highest priority that has arrived
            for (int i = 0; i < n; i++) {
                if (processes.get(i).arrivalTime <= currentTime && processes.get(i).remainingTime > 0) {
                    if (processes.get(i).priority < highestPriority) {
                        highestPriority = processes.get(i).priority;
                        idx = i;
                    } else if (processes.get(i).priority == highestPriority) {
                        if (processes.get(i).arrivalTime < processes.get(idx).arrivalTime) {
                            idx = i;
                        }
                    }
                }
            }

            if (idx != -1) {
                // Execute the selected process for 1 unit of time
                processes.get(idx).remainingTime--;
                currentTime++;

                // If the process is completed
                if (processes.get(idx).remainingTime == 0) {
                    completed++;
                    processes.get(idx).completionTime = currentTime;
                    processes.get(idx).turnAroundTime = processes.get(idx).completionTime - processes.get(idx).arrivalTime;
                    processes.get(idx).waitingTime = processes.get(idx).turnAroundTime - processes.get(idx).burstTime;

                    totalTurnAroundTime += processes.get(idx).turnAroundTime;
                    totalWaitingTime += processes.get(idx).waitingTime;
                }
            } else {
                // If no process is ready to execute, just increment the current time
                currentTime++;
            }
        }
 }



    // Round Robin scheduling method
    public void roundRobin(List<Process> processes, int quantum) {
        Queue<Process> readyQueue = new LinkedList<>();
        List<Process> completedProcesses = new ArrayList<>();
        int currentTime = 0;
        int index = 0;  // To track processes in arrival order

        // Continue until all processes are completed
        while (!readyQueue.isEmpty() || index < processes.size()) {
            // Add new processes to the ready queue that arrive at or before the current time
            while (index < processes.size() && processes.get(index).arrivalTime <= currentTime) {
                readyQueue.add(processes.get(index));
                index++;
            }

            if (!readyQueue.isEmpty()) {
                Process currentProcess = readyQueue.poll();

                // Execute the process for quantum time or remaining time (whichever is smaller)
                int timeToExecute = Math.min(quantum, currentProcess.remainingTime);
                currentTime += timeToExecute;
                currentProcess.remainingTime -= timeToExecute;

                // Check for any new process arrivals during the execution time and add them to the ready queue
                while (index < processes.size() && processes.get(index).arrivalTime <= currentTime) {
                    readyQueue.add(processes.get(index));
                    index++;
                }

                // If process is completed, calculate its times
                if (currentProcess.remainingTime == 0) {
                    currentProcess.completionTime = currentTime;
                    currentProcess.turnAroundTime = currentProcess.completionTime - currentProcess.arrivalTime;
                    currentProcess.waitingTime = currentProcess.turnAroundTime - currentProcess.burstTime;
                    completedProcesses.add(currentProcess);  // Add process to completed list
                } else {
                    // If process is not completed, add it back to the end of the ready queue
                    readyQueue.add(currentProcess);
                }
            } else {
                // If ready queue is empty, advance time to the next process arrival
                if (index < processes.size()) {
                    currentTime = processes.get(index).arrivalTime;
                }
            }
        }
    }

    // Calculate average waiting time and turnaround time for a list of processes
    public double[] calculateAverageTimes(List<Process> processes) {
        double totalWaitingTime = 0, totalTurnAroundTime = 0;
        for (Process p : processes) {
            totalWaitingTime += p.waitingTime;
            totalTurnAroundTime += p.turnAroundTime;
        }
        double avgWaitingTime = totalWaitingTime / processes.size();
        double avgTurnAroundTime = totalTurnAroundTime / processes.size();
        return new double[]{avgWaitingTime, avgTurnAroundTime};
    }
}
