import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Insets;
import java.io.*;
import java.util.*;
import javax.swing.*;

public class PlagiarismDetector extends JFrame {

    JTextField file1Field, file2Field;
    JTextArea resultArea;

    public PlagiarismDetector() {
        setTitle("Plagiarism Detector");
        setSize(700, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(30, 30, 30));

        JLabel title = new JLabel("Plagiarism Detector", SwingConstants.CENTER);
        title.setBounds(150, 20, 400, 40);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel label1 = new JLabel("File 1:");
        label1.setBounds(50, 100, 80, 25);
        label1.setForeground(Color.WHITE);

        file1Field = new JTextField();
        file1Field.setBounds(140, 100, 360, 28);

        JButton browse1 = new JButton("Browse");
        browse1.setBounds(515, 100, 110, 28);
        styleButton(browse1, new Color(70, 130, 180));

        JLabel label2 = new JLabel("File 2:");
        label2.setBounds(50, 150, 80, 25);
        label2.setForeground(Color.WHITE);

        file2Field = new JTextField();
        file2Field.setBounds(140, 150, 360, 28);

        JButton browse2 = new JButton("Browse");
        browse2.setBounds(515, 150, 110, 28);
        styleButton(browse2, new Color(70, 130, 180));

        JButton checkBtn = new JButton("Check Plagiarism");
        checkBtn.setBounds(230, 200, 240, 42);
        styleButton(checkBtn, new Color(34, 139, 34));
        checkBtn.setFont(new Font("Arial", Font.BOLD, 14));

        resultArea = new JTextArea();
        resultArea.setBackground(new Color(20, 20, 20));
        resultArea.setForeground(Color.GREEN);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setMargin(new Insets(6, 8, 6, 8));

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBounds(50, 265, 590, 240);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));

        panel.add(title);
        panel.add(label1);
        panel.add(file1Field);
        panel.add(browse1);
        panel.add(label2);
        panel.add(file2Field);
        panel.add(browse2);
        panel.add(checkBtn);
        panel.add(scrollPane);

        add(panel);

        browse1.addActionListener(e -> chooseFile(file1Field));
        browse2.addActionListener(e -> chooseFile(file2Field));
        checkBtn.addActionListener(e -> process());
    }

    void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    void chooseFile(JTextField field) {
    JFileChooser fc = new JFileChooser();

    fc.setCurrentDirectory(new File("C:\\"));   // start from local disk
    fc.setFileSelectionMode(JFileChooser.FILES_ONLY);

    int result = fc.showOpenDialog(this);

    if (result == JFileChooser.APPROVE_OPTION) {
        File selected = fc.getSelectedFile();
        field.setText(selected.getAbsolutePath());
    }
}

    void process() {
        String path1 = file1Field.getText().trim();
        String path2 = file2Field.getText().trim();

        if (path1.isEmpty() || path2.isEmpty()) {
            showError("Please select both files.");
            return;
        }

        try {
            String text1 = readFile(path1);
            String text2 = readFile(path2);

            String doc1 = cleanText(text1);
            String doc2 = cleanText(text2);

            List<String> w1 = Arrays.stream(doc1.split("\\s+"))
                    .filter(this::isValidWord).toList();

            List<String> w2 = Arrays.stream(doc2.split("\\s+"))
                    .filter(this::isValidWord).toList();

            double j = jaccard(w1, w2);
            double c = cosine(w1, w2);
            double n = ngramSim(w1, w2, 2);

            double finalScore = (0.3 * j) + (0.5 * c) + (0.2 * n);

            Set<String> common = new HashSet<>(w1);
            common.retainAll(new HashSet<>(w2));

            List<String> sortedCommon = new ArrayList<>(common);
            Collections.sort(sortedCommon);

            boolean plag = finalScore >= 0.65;
            resultArea.setForeground(plag ? new Color(255, 80, 80) : new Color(80, 220, 80));

            resultArea.setText(
                    "Jaccard: " + String.format("%.2f%%", j * 100) + "\n" +
                    "Cosine: " + String.format("%.2f%%", c * 100) + "\n" +
                    "Bigram: " + String.format("%.2f%%", n * 100) + "\n" +
                    "---------------------------\n" +
                    "Overall: " + String.format("%.2f%%", finalScore * 100) + "\n\n" +
                    (plag ? "Plagiarism Detected!!!" : "No Significant Plagiarism") +
                    "\n\nCommon Words:\n" + sortedCommon
            );

        } catch (Exception e) {
            showError("Error reading files");
        }
    }

    boolean isValidWord(String w) {
        return w.length() > 2;
    }

    void showError(String msg) {
        resultArea.setForeground(Color.ORANGE);
        resultArea.setText(msg);
    }

    static String readFile(String path) throws Exception {
    File file = new File(path);

    if (!file.exists()) {
        throw new FileNotFoundException("File not found: " + path);
    }

    StringBuilder content = new StringBuilder();

    try (BufferedReader br = new BufferedReader(
            new InputStreamReader(new FileInputStream(file), "UTF-8"))) {

        String line;
        while ((line = br.readLine()) != null) {
            content.append(line).append(" ");
        }
    }

    return content.toString().trim();
}

    static String cleanText(String t) {
        return t.toLowerCase()
                .replaceAll("[^a-z ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    static double jaccard(List<String> a, List<String> b) {
        Set<String> s1 = new HashSet<>(a);
        Set<String> s2 = new HashSet<>(b);
        Set<String> inter = new HashSet<>(s1);
        inter.retainAll(s2);
        Set<String> union = new HashSet<>(s1);
        union.addAll(s2);
        return union.isEmpty() ? 0 : (double) inter.size() / union.size();
    }

    static double cosine(List<String> a, List<String> b) {
        Map<String, Integer> f1 = freq(a);
        Map<String, Integer> f2 = freq(b);

        Set<String> all = new HashSet<>();
        all.addAll(f1.keySet());
        all.addAll(f2.keySet());

        double dot = 0, m1 = 0, m2 = 0;

        for (String w : all) {
            int x = f1.getOrDefault(w, 0);
            int y = f2.getOrDefault(w, 0);
            dot += x * y;
            m1 += x * x;
            m2 += y * y;
        }

        if (m1 == 0 || m2 == 0) return 0;
        return dot / (Math.sqrt(m1) * Math.sqrt(m2));
    }

    static Map<String, Integer> freq(List<String> words) {
        Map<String, Integer> map = new HashMap<>();
        for (String w : words) {
            map.put(w, map.getOrDefault(w, 0) + 1);
        }
        return map;
    }

    static double ngramSim(List<String> a, List<String> b, int n) {
        Set<String> g1 = generateNgrams(a, n);
        Set<String> g2 = generateNgrams(b, n);

        Set<String> inter = new HashSet<>(g1);
        inter.retainAll(g2);

        Set<String> union = new HashSet<>(g1);
        union.addAll(g2);

        return union.isEmpty() ? 0 : (double) inter.size() / union.size();
    }

    static Set<String> generateNgrams(List<String> words, int n) {
        Set<String> set = new HashSet<>();
        for (int i = 0; i <= words.size() - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                sb.append(words.get(i + j)).append(" ");
            }
            set.add(sb.toString().trim());
        }
        return set;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PlagiarismDetector().setVisible(true));
    }
}