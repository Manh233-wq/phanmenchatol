

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;
import java.util.Set;
import javax.swing.table.DefaultTableModel;

public class ServerGUI extends javax.swing.JFrame {

    private ServerSocket serverSocket;
    private Set<PrintWriter> clientWriters = new HashSet<>();
    private boolean isRunning = false;

    public ServerGUI() {
        initComponents();
        // Thiết lập trạng thái ban đầu cho Label
        lblStatus.setText("Trạng thái Server: OFF");
        lblStatus.setForeground(java.awt.Color.RED);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        txtLog = new javax.swing.JTextArea();
        btnStart = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblHistory = new javax.swing.JTable();
        btnRefresh = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Máy Host - Quản lý Chat");

        txtLog.setColumns(20);
        txtLog.setRows(5);
        jScrollPane1.setViewportView(txtLog);

        btnStart.setText("Bắt đầu Server");
        btnStart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStartActionPerformed(evt);
            }
        });

        lblStatus.setText("Trạng thái Server: ");

        tblHistory.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Người gửi", "Nội dung", "Thời gian"
            }
        ));
        jScrollPane2.setViewportView(tblHistory);

        btnRefresh.setText("Xem Lịch Sử");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnStart, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(119, 119, 119)
                        .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 172, Short.MAX_VALUE)
                        .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnStart, javax.swing.GroupLayout.DEFAULT_SIZE, 36, Short.MAX_VALUE)
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>                        

    private void btnStartActionPerformed(java.awt.event.ActionEvent evt) {                                         
        if (!isRunning) { 
            new Thread(() -> {
                try {
                    serverSocket = new ServerSocket(12345);
                    isRunning = true;
                    
                    java.awt.EventQueue.invokeLater(() -> {
                        lblStatus.setText("Trạng thái Server: ON");
                        lblStatus.setForeground(java.awt.Color.GREEN);
                        btnStart.setText("Dừng Server");
                        txtLog.append("--- Server đã bắt đầu tại cổng 12345 ---\n");
                    });

                    while (isRunning) {
                        Socket s = serverSocket.accept();
                        new ClientHandler(s).start();
                    }
                } catch (Exception e) {
                    if (isRunning) {
                        txtLog.append("Lỗi Server: " + e.getMessage() + "\n");
                    }
                }
            }).start();
        } else {
            try {
                isRunning = false;
                if (serverSocket != null) serverSocket.close();
                lblStatus.setText("Trạng thái Server: OFF");
                lblStatus.setForeground(java.awt.Color.RED);
                btnStart.setText("Bắt đầu Server");
                txtLog.append("--- Server đã dừng hoạt động ---\n");
            } catch (Exception e) {
                txtLog.append("Lỗi dừng Server: " + e.getMessage() + "\n");
            }
        }
    }                                        

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {
        DefaultTableModel model = (DefaultTableModel) tblHistory.getModel();
        // Gọi hàm từ DatabaseManager - Cậu cần đảm bảo đã tạo file DatabaseManager.java nhé
        DatabaseManager.loadDataToTable(model);
    }

    private class ClientHandler extends Thread {
        private Socket socket;
        public ClientHandler(Socket s) { this.socket = s; }
        public void run() {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                synchronized (clientWriters) { clientWriters.add(out); }
                
                String msg;
                while ((msg = in.readLine()) != null) {
                    txtLog.append(msg + "\n");
                    txtLog.setCaretPosition(txtLog.getDocument().getLength());

                    if (msg.contains(": ")) {
                        String[] parts = msg.split(": ", 2);
                        DatabaseManager.saveMessage(parts[0], parts[1]);
                    }

                    synchronized (clientWriters) {
                        for (PrintWriter writer : clientWriters) writer.println(msg);
                    }
                }
            } catch (Exception e) {}
        }
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new ServerGUI().setVisible(true));
    }

    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnStart;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JTable tblHistory;
    private javax.swing.JTextArea txtLog;
}