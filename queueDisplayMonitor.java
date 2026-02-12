import java.awt.*;
import java.time.*;
import java.time.format.*;
import javax.swing.*;
import javax.swing.border.*;

public class queueDisplayMonitor {

    static JLabel c1Now, c1Type, c1Trans;
    static JLabel c2Now, c2Type, c2Trans;

    static JLabel skippedList;
    static JLabel announcementText;
    static JLabel nextInlineText;

    public static void monitor() {

        JFrame frame = new JFrame("I_QUEUE • QUEUE DISPLAY MONITOR");
        frame.setSize(1400, 800);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);
        frame.setResizable(false);

        Color navy = new Color(49, 55, 114, 255);
        Color red = new Color(151, 44, 52, 255);
        Color borderCol = new Color(0, 0, 0, 80);

        Color softBg = new Color(238, 240, 255);
        Color cardWhite = new Color(255, 255, 255, 245);
        Color mutedText = new Color(0, 0, 0, 140);

        JPanel bg = new JPanel();
        bg.setBounds(0, 0, 1400, 800);
        bg.setLayout(null);
        bg.setBackground(softBg);
        frame.add(bg);

        JPanel topPanel = new JPanel();
        topPanel.setBackground(red);
        topPanel.setBounds(0, 0, 1400, 60);
        topPanel.setLayout(null);
        topPanel.setBorder(new MatteBorder(0, 0, 6, 0, new Color(0, 0, 0, 90)));
        bg.add(topPanel);

        JLabel logo = new JLabel();
        logo.setBounds(20, 6, 120, 48);
        try {
            ImageIcon icon = new ImageIcon("bg/logo1.png");
            Image img = icon.getImage().getScaledInstance(120, 48, Image.SCALE_SMOOTH);
            logo.setIcon(new ImageIcon(img));
        } catch (Exception e) {

        }
        topPanel.add(logo);

        JLabel title = new JLabel("QUEUE DISPLAY MONITOR");
        title.setBounds(0, 24, 1400, 20);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 20));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(title);

        
        JLabel dateLabel = new JLabel();
        dateLabel.setBounds(1080, 5, 300, 18);
        dateLabel.setForeground(Color.WHITE);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        topPanel.add(dateLabel);

        JLabel timeLabel = new JLabel();
        timeLabel.setBounds(1080, 25, 300, 24);
        timeLabel.setForeground(Color.WHITE);
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        topPanel.add(timeLabel);

        // Auto-updating clock (same as admin)
        Timer clockTimer = new Timer(1000, e -> {
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
            DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("hh:mm a");
            dateLabel.setText(now.format(dateFormat));
            timeLabel.setText(now.format(timeFormat));
        });
        clockTimer.start();

        JPanel c1Card = createCard(bg, 60, 90, 410, 370, cardWhite, borderCol);
        JPanel c2Card = createCard(bg, 495, 90, 410, 370, cardWhite, borderCol);
        JPanel skCard = createCard(bg, 930, 90, 410, 370, cardWhite, borderCol);

        JPanel c1Head = createStrip(c1Card, 0, 0, 410, 55, navy, borderCol);
        JLabel c1Title = createStripTitle("COUNTER 1");
        c1Title.setBounds(0, 0, 410, 55);
        c1Head.add(c1Title);

        JLabel c1Lbl = new JLabel("NOW SERVING");
        c1Lbl.setBounds(0, 75, 410, 18);
        c1Lbl.setForeground(mutedText);
        c1Lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        c1Lbl.setHorizontalAlignment(SwingConstants.CENTER);
        c1Card.add(c1Lbl);

        c1Now = new JLabel("Q012");
        c1Now.setBounds(0, 95, 410, 80);
        c1Now.setForeground(navy);
        c1Now.setFont(new Font("Segoe UI", Font.BOLD, 64));
        c1Now.setHorizontalAlignment(SwingConstants.CENTER);
        c1Card.add(c1Now);

        c1Type = new JLabel("Type: PRIORITY");
        c1Type.setBounds(0, 190, 410, 22);
        c1Type.setForeground(new Color(0, 0, 0, 170));
        c1Type.setFont(new Font("Segoe UI", Font.BOLD, 14));
        c1Type.setHorizontalAlignment(SwingConstants.CENTER);
        c1Card.add(c1Type);

        c1Trans = new JLabel("Transaction: RENEWAL");
        c1Trans.setBounds(0, 215, 410, 22);
        c1Trans.setForeground(new Color(0, 0, 0, 170));
        c1Trans.setFont(new Font("Segoe UI", Font.BOLD, 14));
        c1Trans.setHorizontalAlignment(SwingConstants.CENTER);
        c1Card.add(c1Trans);

        // ---- Counter 2 header strip ----
        JPanel c2Head = createStrip(c2Card, 0, 0, 410, 55, navy, borderCol);
        JLabel c2Title = createStripTitle("COUNTER 2");
        c2Title.setBounds(0, 0, 410, 55);
        c2Head.add(c2Title);

        // Counter 2 content
        JLabel c2Lbl = new JLabel("NOW SERVING");
        c2Lbl.setBounds(0, 75, 410, 18);
        c2Lbl.setForeground(mutedText);
        c2Lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        c2Lbl.setHorizontalAlignment(SwingConstants.CENTER);
        c2Card.add(c2Lbl);

        c2Now = new JLabel("Q013");
        c2Now.setBounds(0, 95, 410, 80);
        c2Now.setForeground(navy);
        c2Now.setFont(new Font("Segoe UI", Font.BOLD, 64));
        c2Now.setHorizontalAlignment(SwingConstants.CENTER);
        c2Card.add(c2Now);

        c2Type = new JLabel("Type: REGULAR");
        c2Type.setBounds(0, 190, 410, 22);
        c2Type.setForeground(new Color(0, 0, 0, 170));
        c2Type.setFont(new Font("Segoe UI", Font.BOLD, 14));
        c2Type.setHorizontalAlignment(SwingConstants.CENTER);
        c2Card.add(c2Type);

        c2Trans = new JLabel("Transaction: CLAIMING");
        c2Trans.setBounds(0, 215, 410, 22);
        c2Trans.setForeground(new Color(0, 0, 0, 170));
        c2Trans.setFont(new Font("Segoe UI", Font.BOLD, 14));
        c2Trans.setHorizontalAlignment(SwingConstants.CENTER);
        c2Card.add(c2Trans);

        // ---- Skipped header strip ----
        JPanel skHead = createStrip(skCard, 0, 0, 410, 55, navy, borderCol);
        JLabel skTitle = createStripTitle("SKIPPED / HOLD");
        skTitle.setBounds(0, 0, 410, 55);
        skHead.add(skTitle);

        JLabel skLbl = new JLabel("NO SHOW / TO BE RECALLED");
        skLbl.setBounds(0, 75, 410, 18);
        skLbl.setForeground(mutedText);
        skLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        skLbl.setHorizontalAlignment(SwingConstants.CENTER);
        skCard.add(skLbl);

        // Skipped list (minimal)
        skippedList = new JLabel("<html><div style='text-align:center;'>Q009<br>Q010<br>Q011<br>---</div></html>");
        skippedList.setBounds(0, 110, 410, 200);
        skippedList.setForeground(navy);
        skippedList.setFont(new Font("Segoe UI", Font.BOLD, 34));
        skippedList.setHorizontalAlignment(SwingConstants.CENTER);
        skCard.add(skippedList);

        // ====== ANNOUNCEMENT (matches your admin tableBg style) ======
        JPanel annWrap = createCard(bg, 60, 480, 1280, 130, cardWhite, borderCol);

        JLabel annLbl = new JLabel("ANNOUNCEMENT:");
        annLbl.setBounds(20, 12, 200, 18);
        annLbl.setForeground(new Color(0, 0, 0, 200));
        annLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        annWrap.add(annLbl);

        JPanel annBar = new JPanel();
        annBar.setBounds(20, 40, 1240, 70);
        annBar.setLayout(null);
        annBar.setBackground(navy);
        annBar.setBorder(new MatteBorder(2, 2, 2, 2, borderCol));
        annWrap.add(annBar);

        announcementText = new JLabel("Q012 please proceed to COUNTER 1");
        announcementText.setBounds(0, 0, 1240, 70);
        announcementText.setForeground(Color.WHITE);
        announcementText.setFont(new Font("Segoe UI", Font.BOLD, 34));
        announcementText.setHorizontalAlignment(SwingConstants.CENTER);
        annBar.add(announcementText);

        // ====== NEXT IN LINE (clean strip) ======
        JPanel nextWrap = createCard(bg, 60, 630, 1280, 115, cardWhite, borderCol);

        JLabel nextLbl = new JLabel("NEXT IN LINE:");
        nextLbl.setBounds(20, 12, 200, 18);
        nextLbl.setForeground(new Color(0, 0, 0, 200));
        nextLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nextWrap.add(nextLbl);

        JPanel nextBar = new JPanel();
        nextBar.setBounds(20, 38, 1240, 60);
        nextBar.setLayout(null);
        nextBar.setBackground(new Color(205, 208, 245));
        nextBar.setBorder(new MatteBorder(2, 2, 2, 2, borderCol));
        nextWrap.add(nextBar);

        nextInlineText = new JLabel("Q002  |  Q003  |  Q004  |  Q005  |  Q006");
        nextInlineText.setBounds(0, 0, 1240, 60);
        nextInlineText.setForeground(navy);
        nextInlineText.setFont(new Font("Segoe UI", Font.BOLD, 28));
        nextInlineText.setHorizontalAlignment(SwingConstants.CENTER);
        nextBar.add(nextInlineText);


        // ===== Live refresh (reads from queueManager every second) =====
        Runnable refreshUI = () -> {

            boolean openNow = queueManager.isQueueOpen();

            // Serving
            setCounterServing("C1", c1Now, c1Type, c1Trans);
            setCounterServing("C2", c2Now, c2Type, c2Trans);

            // Skipped list (top 6)
            java.util.List<String> skipped = new java.util.ArrayList<>();
            for (String[] row : queueManager.queueList) {
                if (row == null) continue;
                String st = row[queueManager.COL_STATUS];
                String s = (st == null) ? "" : st.trim();
                if (s.equalsIgnoreCase("Skipped")) {
                    String qno = row[queueManager.COL_QUEUE_NO];
                    if (qno != null && !qno.trim().isEmpty()) skipped.add(qno.trim());
                }
            }
            int max = Math.min(6, skipped.size());
            StringBuilder skHtml = new StringBuilder("<html><div style='text-align:center;'>");
            if (max == 0) {
                skHtml.append("---");
            } else {
                for (int i = 0; i < max; i++) {
                    skHtml.append(skipped.get(i));
                    if (i != max - 1) skHtml.append("<br>");
                }
            }
            skHtml.append("</div></html>");
            skippedList.setText(skHtml.toString());

            // Next in line (first 6 waiting-ish)
            java.util.List<String> next = new java.util.ArrayList<>();
            for (String[] row : queueManager.queueList) {
                if (row == null) continue;
                String st = row[queueManager.COL_STATUS];
                String s = (st == null) ? "" : st.trim();

                boolean isWaiting = s.isEmpty() || s.equalsIgnoreCase("Waiting");
                boolean isBlocked = s.equalsIgnoreCase("Serving") || s.equalsIgnoreCase("Skipped")
                        || s.equalsIgnoreCase("Done") || s.equalsIgnoreCase("Cancelled");

                if (isWaiting && !isBlocked) {
                    String qno = row[queueManager.COL_QUEUE_NO];
                    if (qno != null && !qno.trim().isEmpty()) next.add(qno.trim());
                }
                if (next.size() >= 6) break;
            }

            if (!openNow) {
                announcementText.setText("QUEUE IS CLOSED • PLEASE WAIT FOR THE ADMIN");
                nextInlineText.setText("NEXT IN LINE: ---");
            } else {
                // Announcement: prefer a serving customer if any
                String ann = buildAnnouncementFromServing();
                announcementText.setText(ann);
                nextInlineText.setText("NEXT IN LINE: " + (next.isEmpty() ? "---" : String.join("  |  ", next)));
            }
        };

        refreshUI.run();
        new Timer(1000, e -> refreshUI.run()).start();

        frame.setVisible(true);
    }


    static void setCounterServing(String counterCode, JLabel now, JLabel type, JLabel trans) {
        String[] row = queueManager.getServingRowForCounter(counterCode);
        if (row == null) {
            now.setText("---");
            type.setText("Type: ---");
            trans.setText("Transaction: ---");
            return;
        }
        String qno = row[queueManager.COL_QUEUE_NO];
        String ty = row[queueManager.COL_TYPE];
        String tr = row[queueManager.COL_TRANS];

        now.setText(qno == null ? "---" : qno);
        type.setText("Type: " + (ty == null ? "---" : ty.toUpperCase()));
        trans.setText("Transaction: " + (tr == null ? "---" : tr.toUpperCase()));
    }

    static String buildAnnouncementFromServing() {
        // Prefer showing a currently serving customer
        String[] c1 = queueManager.getServingRowForCounter("C1");
        if (c1 != null) {
            String q = c1[queueManager.COL_QUEUE_NO];
            if (q != null && !q.trim().isEmpty()) {
                return q.trim() + " PLEASE PROCEED TO COUNTER 1";
            }
        }
        String[] c2 = queueManager.getServingRowForCounter("C2");
        if (c2 != null) {
            String q = c2[queueManager.COL_QUEUE_NO];
            if (q != null && !q.trim().isEmpty()) {
                return q.trim() + " PLEASE PROCEED TO COUNTER 2";
            }
        }
        return "PLEASE WAIT FOR YOUR NUMBER";
    }

    static JPanel createCard(JPanel parent, int x, int y, int w, int h, Color bg, Color borderCol) {
        JPanel p = new JPanel();
        p.setBounds(x, y, w, h);
        p.setLayout(null);
        p.setBackground(bg);
        p.setBorder(new MatteBorder(2, 2, 2, 2, borderCol));
        parent.add(p);
        return p;
    }

    static JPanel createStrip(JPanel parent, int x, int y, int w, int h, Color bg, Color borderCol) {
        JPanel p = new JPanel();
        p.setBounds(x, y, w, h);
        p.setLayout(null);
        p.setBackground(bg);
        p.setBorder(new MatteBorder(0, 0, 2, 0, borderCol));
        parent.add(p);
        return p;
    }

    static JLabel createStripTitle(String text) {
        JLabel t = new JLabel(text);
        t.setForeground(Color.WHITE);
        t.setFont(new Font("Segoe UI", Font.BOLD, 18));
        t.setHorizontalAlignment(SwingConstants.CENTER);
        return t;
    }
    public static void main(String[] args) {
        monitor();
    }
}
