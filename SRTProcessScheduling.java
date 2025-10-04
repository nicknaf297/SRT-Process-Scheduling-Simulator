//Nik Ameer Faiq bin Nik Muhd Aslan
//Shortest Remaining Time Scheduling Simulator
//TT4L, Lecturer: Ng Hu

import java.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

class SRTProcessScheduling 
{
    int numOfProcess = 0;
    public static void main(String[] a) {
        SRTGUI Prog = new SRTGUI();
    }

    int getProcessId(Process p) {
        return p.id;
    }
}

class Process {
    int id;
    String processName;
    int arrivalTime;
    int burstTime;
    int priority;
    int finalTime;
    int turnaroundTime;
    int waitingTime;
    int remainingTime;

    Process(int i, int at, int bt, int p) {
        id = i;
        processName = "P" + i;
        arrivalTime = at;
        burstTime = bt;
        priority = p;
        remainingTime = bt;
    }

    void setFinalTime(int t) {
        finalTime = t;
    }

    void calculate() {
        turnaroundTime = finalTime - arrivalTime;
        waitingTime = turnaroundTime - burstTime;
    }
}

class ProcessPanel extends JPanel{
    String processName;
    int startTime;

    ProcessPanel(String name, int st) {
        processName = name;
        startTime = st;
        setPreferredSize(new Dimension(100, 60));
        setLayout(new GridLayout(2, 0));
        JPanel boxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        //Populate boxPanel
        boxPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        boxPanel.add(new JLabel(name));

        //Populate timePanel
        timePanel.add(new JLabel(Integer.toString(startTime)));

        add(boxPanel);
        add(timePanel);
    }

    void printPanel() {
        System.out.print(processName + "   |");
    }
    void printTime() {
        System.out.printf("%-6s", startTime);
    }
}

class SRTGUI extends JFrame {
    int numOfProcess;
    int totalTime = 0;
    int currentProcess = 0;
    int processesDone = 0;
    boolean processRunning = false;
    boolean processArrived = false;
    boolean processFinished = false;
    ArrayList <Process> evaluatingProcesses = new ArrayList<>();
    ArrayList <ProcessPanel> ganttChart = new ArrayList<>();
    Font titleFont = new Font("Sans-serif", Font.BOLD, 20);

    public SRTGUI() {
        super("Shortest Remaining Time (SRT) Scheduler Simulator");
        setSize(1080, 720);
        setLayout(new BorderLayout());

        //GET NUMBER OF PROCESS - GUI AND CODE
        JPanel numProcessJPanel = new JPanel();
        numProcessJPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        JTextField numProcessField = new JTextField(10);
        JButton confirmNumButton = new JButton("Confirm");

        JPanel ganttChartAreaPanel = new JPanel(new GridLayout(2, 0));
        ganttChartAreaPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        JPanel GCAPanel1 = new JPanel();    //For GANTT CHART TITLE
        JPanel GCAPanel2 = new JPanel(new FlowLayout(FlowLayout.CENTER, -1, 0));    //For gantt chart visualization
        JLabel ganttChartTitle = new JLabel("GANTT CHART");
        ganttChartTitle.setFont(titleFont);
        GCAPanel1.add(ganttChartTitle);

        ganttChartAreaPanel.add(GCAPanel1);
        ganttChartAreaPanel.add(GCAPanel2);

        numProcessJPanel.add(new JLabel("Enter number of processes: "));
        numProcessJPanel.add(numProcessField);
        numProcessJPanel.add(confirmNumButton);

        JPanel resultAreaPanel = new JPanel();
        resultAreaPanel.setPreferredSize(new Dimension(1080, 500));
        resultAreaPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        JPanel RAPanel1 = new JPanel();    //For RESULTS TITLE
        JLabel resultTitle = new JLabel("RESULT TABLE");
        resultTitle.setFont(titleFont);
        RAPanel1.add(resultTitle);
        RAPanel1.setPreferredSize(new Dimension(1080, 50));

        GridLayout gL = new GridLayout(0, 6);
        gL.setHgap(20);
        JPanel RAPanel2 = new JPanel(gL);    //For gantt chart visualization
        JPanel RAPanel3 = new JPanel();      //For average visualization
        RAPanel3.setPreferredSize(new Dimension(1080, 50));

        resultAreaPanel.add(RAPanel1);
        resultAreaPanel.add(RAPanel2);
        resultAreaPanel.add(RAPanel3);

        //WHEN CONFIRM IS CLICKED - get number of process and get process info (message dialog)
        confirmNumButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                numOfProcess = Integer.parseInt(numProcessField.getText());

                //Create processes
                Process[] process = new Process[numOfProcess];
                JLabel[] nameLabel = new JLabel[numOfProcess];
                JTextField[] burstTimeField = new JTextField[numOfProcess];
                JTextField[] arrivalTimeField = new JTextField[numOfProcess];
                JTextField[] priorityField = new JTextField[numOfProcess];

                //Creating GUI for message dialog
                JPanel inputPanel = new JPanel(new GridLayout(0, 4));
                inputPanel.add(new JLabel("Process"));
                inputPanel.add(new JLabel("Burst Time"));
                inputPanel.add(new JLabel("Arrival Time"));
                inputPanel.add(new JLabel("Priority"));

                for (int i = 0; i < numOfProcess; i++) {
                    nameLabel[i] = new JLabel("P" + i); 
                    burstTimeField[i] = new JTextField(5);
                    arrivalTimeField[i] = new JTextField(5);
                    priorityField[i] = new JTextField(5);

                    inputPanel.add(nameLabel[i]);
                    inputPanel.add(burstTimeField[i]);
                    inputPanel.add(arrivalTimeField[i]);
                    inputPanel.add(priorityField[i]);
                }

                JOptionPane.showMessageDialog(null, inputPanel);

                //If OK is clicked - create the processes
                if (JOptionPane.OK_OPTION == 0) {
                    for (int i = 0; i < numOfProcess; i++) {
                        int at = Integer.parseInt(arrivalTimeField[i].getText());
                        int bt = Integer.parseInt(burstTimeField[i].getText());
                        int p = Integer.parseInt(priorityField[i].getText());
                        process[i] = new Process(i, at, bt, p);
                    }

                    //SRT ALGORITHM
                    //Calculate total time
                    for (int i = 0; i < numOfProcess; i++) {
                        totalTime = totalTime + process[i].burstTime;
                    }

                    //Scheduling Process
                    for (int time = 0; time <= totalTime; time++) {

                        //HANDLING ARRIVAL PROCESS
                        //Determine if a process has arrived
                        for (int i = 0; i < numOfProcess; i++) {
                            if (process[i].arrivalTime == time && process[i].remainingTime != 0) {
                                processArrived = true;
                                evaluatingProcesses.add(process[i]);
                            }
                        }

                        //IF PROCESS IS FINISHED
                        if (process[currentProcess].remainingTime == 0) {
                            processesDone++;
                            processFinished = true;
                            process[currentProcess].setFinalTime(time);
                            if (processesDone == numOfProcess) {
                                break;
                            }
                            //Find process with lowest remaining time
                            for (int i = 0; i < numOfProcess; i++) {
                                if (process[i].arrivalTime <= time && process[i].remainingTime != 0) {
                                    evaluatingProcesses.add(process[i]);
                                }
                            }
                            int temp = 0;
                            for (int i = 0; i < evaluatingProcesses.size(); i++) {

                                if (evaluatingProcesses.get(i).remainingTime < evaluatingProcesses.get(temp).remainingTime) {
                                    temp = i;
                                }
                                //If remaining time same, proceed to find the lowest arrival time
                                else if (evaluatingProcesses.get(i).remainingTime == evaluatingProcesses.get(temp).remainingTime) {
                                    if (evaluatingProcesses.get(i).arrivalTime <= evaluatingProcesses.get(temp).arrivalTime) {
                                        temp = i;
                                    }
                                }
                            }

                            currentProcess = evaluatingProcesses.get(temp).id;

                            if (!processArrived) {   //If a process arrives, need to evaluate with the processes as well
                                evaluatingProcesses.clear();
                            }
                        }

                        //Find the process with the smallest remaining time
                        if (processArrived) {
                            evaluatingProcesses.add(process[currentProcess]);
                            int temp = 0;
                            for (int i = 0; i < evaluatingProcesses.size(); i++) {

                                if (evaluatingProcesses.get(i).remainingTime < evaluatingProcesses.get(temp).remainingTime) {
                                    temp = i;
                                }
                                //If remaining time same, proceed to find the lowest arrival time
                                else if (evaluatingProcesses.get(i).remainingTime == evaluatingProcesses.get(temp).remainingTime) {
                                    if (evaluatingProcesses.get(i).arrivalTime <= evaluatingProcesses.get(temp).arrivalTime) {
                                        temp = i;
                                    }
                                }
                            }
                            currentProcess = evaluatingProcesses.get(temp).id;
                            evaluatingProcesses.clear();
                        }

                        //Create gantt chart
                        if (processArrived || processFinished) {
                            ganttChart.add(new ProcessPanel(process[currentProcess].processName, time));
                            processArrived = false;
                            processFinished = false;
                            processRunning = true;
                        }


                        if (processRunning) {
                            //System.out.print(time + ": ");
                            //System.out.print(process[currentProcess].remainingTime + " ");
                            //System.out.print(process[currentProcess].processName + " \n");
                            process[currentProcess].remainingTime--;
                        }
                    }

                    for (int i = 0; i < ganttChart.size(); i++) {
                        GCAPanel2.add(ganttChart.get(i));
                    }

                    //Panel for final time - Not a very elegant way but it gets the job done
                    JPanel finalTimePanel = new JPanel();
                    finalTimePanel.setPreferredSize(new Dimension(15, 60));
                    finalTimePanel.setLayout(new GridLayout(2, 0));
                    JPanel uPanel = new JPanel();  //Will be emptyy
                    JPanel dPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            
                    //Populate dPanel
                    dPanel.add(new JLabel(Integer.toString(totalTime)));
            
                    finalTimePanel.add(uPanel);
                    finalTimePanel.add(dPanel);
                    GCAPanel2.add(finalTimePanel);

                    GCAPanel2.revalidate();

                    //RESULT CALCULATION + GUI
                    RAPanel2.add(new JLabel("Process"));
                    RAPanel2.add(new JLabel("Arrival time"));
                    RAPanel2.add(new JLabel("Final time"));
                    RAPanel2.add(new JLabel("Turnaround time"));
                    RAPanel2.add(new JLabel("Burst time"));
                    RAPanel2.add(new JLabel("Waiting time"));

                    for (int i = 0; i < process.length; i++) {
                        process[i].calculate();

                        Process cp = process[i];
                        RAPanel2.add(new JLabel(cp.processName));
                        RAPanel2.add(new JLabel(Integer.toString(cp.arrivalTime)));
                        RAPanel2.add(new JLabel(Integer.toString(cp.finalTime)));
                        RAPanel2.add(new JLabel(Integer.toString(cp.turnaroundTime)));
                        RAPanel2.add(new JLabel(Integer.toString(cp.burstTime)));
                        RAPanel2.add(new JLabel(Integer.toString(cp.waitingTime)));
                    }

                    RAPanel3.add(new JLabel("Average Waiting Time: " + getAvgWaitingTime(process)));
                    RAPanel3.add(new JLabel("Average Turnaround Time: " + getAvgTATime(process)));

                    RAPanel2.revalidate();
                    RAPanel3.revalidate();
                }
            }
        });

        add(numProcessJPanel, BorderLayout.NORTH);
        add(ganttChartAreaPanel, BorderLayout.CENTER);
        add(resultAreaPanel, BorderLayout.SOUTH);
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    String getAvgWaitingTime(Process[] process) {
        double total = 0;
        for (int i = 0; i < process.length; i++) {
            total = total + process[i].waitingTime;
        }
        double average = total/process.length;
        return Double.toString(average);
    }
    String getAvgTATime(Process[] process) {
        double total = 0;
        for (int i = 0; i < process.length; i++) {
            total = total + process[i].turnaroundTime;
        }
        double average = total/process.length;
        return Double.toString(average);
    }
}