package textanalyzer;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.DefaultEditorKit;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextAnalyzerApp extends JFrame {
    private final JTextArea txtEntrada = new JTextArea(8, 60);
    private final JButton btnProcesar = new JButton("Procesar");

    private final JLabel lblLongitud = new JLabel("-");
    private final JLabel lblTotalPalabras = new JLabel("-");
    private final JLabel lblPrimeraLetra = new JLabel("-");
    private final JLabel lblUltimaLetra = new JLabel("-");
    private final JLabel lblLetraCentral = new JLabel("-");

    private final JLabel lblPrimeraPalabra = new JLabel("-");
    private final JLabel lblPalabraCentral = new JLabel("-");
    private final JLabel lblUltimaPalabra = new JLabel("-");

    private final JLabel lblA = new JLabel("0");
    private final JLabel lblE = new JLabel("0");
    private final JLabel lblI = new JLabel("0");
    private final JLabel lblO = new JLabel("0");
    private final JLabel lblU = new JLabel("0");

    private final JLabel lblPar = new JLabel("0");
    private final JLabel lblImpar = new JLabel("0");

    private final JTextArea txtMurcielago = new JTextArea(3, 60);

    private File currentFile = null;
    private boolean openedFromFile = false;

    public TextAnalyzerApp() {
        super("PROGRAMACIÓN II – MANEJO DE CADENAS");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(880, 640));

        setJMenuBar(createMenuBar());

        txtEntrada.setLineWrap(true);
        txtEntrada.setWrapStyleWord(true);
        JScrollPane spEntrada = new JScrollPane(txtEntrada);

        JPanel north = new JPanel(new BorderLayout());
        north.setBorder(BorderFactory.createTitledBorder("Ingrese un texto o abra un archivo"));
        north.add(spEntrada, BorderLayout.CENTER);
        JPanel pBtn = new JPanel();
        pBtn.add(btnProcesar);
        north.add(pBtn, BorderLayout.SOUTH);

        JPanel left = new JPanel(new GridLayout(0, 1, 4, 4));
        left.add(makeRow("Longitud del texto:", lblLongitud));
        left.add(makeRow("Total de palabras:", lblTotalPalabras));
        left.add(makeRow("Primer letra del texto:", lblPrimeraLetra));
        left.add(makeRow("Última letra del texto:", lblUltimaLetra));
        left.add(makeRow("Letra central del texto:", lblLetraCentral));
        left.add(makeRow("Primera palabra:", lblPrimeraPalabra));
        left.add(makeRow("Palabra central:", lblPalabraCentral));
        left.add(makeRow("Última palabra:", lblUltimaPalabra));
        left.add(makeRow("Palabras con cantidad de caracteres par:", lblPar));
        left.add(makeRow("Palabras con cantidad de caracteres impar:", lblImpar));

        JPanel right = new JPanel(new GridLayout(0, 1, 4, 4));
        right.add(makeRow("Repeticiones de 'A', 'a' o 'á':", lblA));
        right.add(makeRow("Repeticiones de 'E', 'e' o 'é':", lblE));
        right.add(makeRow("Repeticiones de 'I', 'i' o 'í':", lblI));
        right.add(makeRow("Repeticiones de 'O', 'o' u 'ó':", lblO));
        right.add(makeRow("Repeticiones de 'U', 'u' o 'ü':", lblU));

        JPanel center = new JPanel(new GridLayout(1, 2, 16, 8));
        center.add(wrapTitled(left, "Estadísticas"));
        center.add(wrapTitled(right, "Conteo de vocales"));

        txtMurcielago.setEditable(false);
        txtMurcielago.setLineWrap(true);
        txtMurcielago.setWrapStyleWord(true);
        JPanel south = new JPanel(new BorderLayout());
        south.setBorder(BorderFactory.createTitledBorder("TRADUCCIÓN A CLAVE MURCIÉLAGO"));
        south.add(new JScrollPane(txtMurcielago), BorderLayout.CENTER);

        add(north, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        btnProcesar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { analyze(); }
        });

        addClipboardKeyBindings();

        pack();
        setLocationRelativeTo(null);
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu mArchivo = new JMenu("Archivo");
        JMenuItem miAbrir = new JMenuItem("Abrir");
        miAbrir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK));
        miAbrir.addActionListener(new ActionListener(){ public void actionPerformed(ActionEvent e){ doOpen(); }});

        JMenuItem miGuardar = new JMenuItem("Guardar");
        miGuardar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_G, InputEvent.CTRL_DOWN_MASK));
        miGuardar.addActionListener(new ActionListener(){@Override
 public void actionPerformed(ActionEvent e){ doSave(); }});

        JMenuItem miGuardarComo = new JMenuItem("Guardar como");
        miGuardarComo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F12, 0));
        miGuardarComo.addActionListener(new ActionListener(){@Override
 public void actionPerformed(ActionEvent e){ doSaveAs(); }});

        mArchivo.add(miAbrir);
        mArchivo.add(miGuardar);
        mArchivo.add(miGuardarComo);

        JMenu mEditar = new JMenu("Editar");
        JMenuItem miCopiar = new JMenuItem(new DefaultEditorKit.CopyAction());
        miCopiar.setText("Copiar");
        miCopiar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));

        JMenuItem miCortar = new JMenuItem(new DefaultEditorKit.CutAction());
        miCortar.setText("Cortar");
        miCortar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));

        JMenuItem miPegar = new JMenuItem(new DefaultEditorKit.PasteAction());
        miPegar.setText("Pegar");
        miPegar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK));

        JMenuItem miBuscar = new JMenuItem("Buscar");
        miBuscar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_B, InputEvent.CTRL_DOWN_MASK));
        miBuscar.addActionListener(new ActionListener(){@Override
 public void actionPerformed(ActionEvent e){ doFind(); }});

        JMenuItem miReemplazar = new JMenuItem("Reemplazar");
        miReemplazar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK));
        miReemplazar.addActionListener(new ActionListener(){ public void actionPerformed(ActionEvent e){ doReplace(); }});

        mEditar.add(miCortar);
        mEditar.add(miCopiar);
        mEditar.add(miPegar);
        mEditar.addSeparator();
        mEditar.add(miBuscar);
        mEditar.add(miReemplazar);

        bar.add(mArchivo);
        bar.add(mEditar);
        return bar;
    }

    private JPanel makeRow(String label, JComponent value) {
        JPanel p = new JPanel(new BorderLayout());
        JLabel l = new JLabel(label);
        p.add(l, BorderLayout.WEST);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private JComponent wrapTitled(JComponent c, String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private void addClipboardKeyBindings() {
        InputMap im = txtEntrada.getInputMap();
        ActionMap am = txtEntrada.getActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK), DefaultEditorKit.copyAction);
        am.put(DefaultEditorKit.copyAction, new DefaultEditorKit.CopyAction());
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK), DefaultEditorKit.cutAction);
        am.put(DefaultEditorKit.cutAction, new DefaultEditorKit.CutAction());
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK), DefaultEditorKit.pasteAction);
        am.put(DefaultEditorKit.pasteAction, new DefaultEditorKit.PasteAction());
    }

    private void doOpen() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
        int r = fc.showOpenDialog(this);
        if (r == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            try {
                String text = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
                txtEntrada.setText(text);
                currentFile = f;
                openedFromFile = true;
                setTitle(f.getName() + " – MANEJO DE CADENAS");
            } catch (IOException ex) {
                showError("No se pudo abrir el archivo: " + ex.getMessage());
            }
        }
    }

    private void doSave() {
        if (openedFromFile && currentFile != null) {
            writeToFile(currentFile);
        } else {
            doSaveAs();
        }
    }

    private void doSaveAs() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
        int r = fc.showSaveDialog(this);
        if (r == JFileChooser.APPROVE_OPTION) {
            File f = ensureTxtExtension(fc.getSelectedFile());
            writeToFile(f);
            currentFile = f;
            openedFromFile = true;
            setTitle(f.getName() + " – MANEJO DE CADENAS");
        }
    }

    private void writeToFile(File f) {
        try {
            Writer w = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8);
            try { w.write(txtEntrada.getText()); } finally { w.close(); }
            JOptionPane.showMessageDialog(this, "Archivo guardado correctamente.");
        } catch (IOException ex) {
            showError("No se pudo guardar: " + ex.getMessage());
        }
    }

    private File ensureTxtExtension(File f) {
        if (!f.getName().toLowerCase(Locale.ROOT).endsWith(".txt")) {
            return new File(f.getParentFile(), f.getName() + ".txt");
        }
        return f;
    }

    private void doFind() {
        String q = JOptionPane.showInputDialog(this, "Buscar texto:");
        if (q == null || q.isEmpty()) return;
        String content = txtEntrada.getText();
        int idx = content.indexOf(q);
        if (idx >= 0) {
            txtEntrada.requestFocusInWindow();
            txtEntrada.select(idx, idx + q.length());
        } else {
            JOptionPane.showMessageDialog(this, "Cadena no encontrada.");
        }
    }

    private void doReplace() {
        JPanel panel = new JPanel(new GridLayout(0, 1));
        JTextField tFind = new JTextField();
        JTextField tRepl = new JTextField();
        panel.add(new JLabel("Buscar:"));
        panel.add(tFind);
        panel.add(new JLabel("Reemplazar con:"));
        panel.add(tRepl);
        int r = JOptionPane.showConfirmDialog(this, panel, "Reemplazar", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            String q = tFind.getText();
            String repl = tRepl.getText();
            if (!q.isEmpty()) {
                txtEntrada.setText(txtEntrada.getText().replace(q, repl));
            }
        }
    }

    private void analyze() {
        String text = txtEntrada.getText();
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            clearResults();
            return;
        }
        lblLongitud.setText(String.valueOf(text.length()));

        List<String> words = tokenizeWords(text);
        lblTotalPalabras.setText(String.valueOf(words.size()));

        char firstChar = trimmed.charAt(0);
        char lastChar = trimmed.charAt(trimmed.length() - 1);
        char middleChar = trimmed.charAt((trimmed.length() - 1) / 2);
        lblPrimeraLetra.setText(String.valueOf(firstChar));
        lblUltimaLetra.setText(String.valueOf(lastChar));
        lblLetraCentral.setText(String.valueOf(middleChar));

        if (!words.isEmpty()) {
            lblPrimeraPalabra.setText(words.get(0));
            lblUltimaPalabra.setText(words.get(words.size() - 1));
            lblPalabraCentral.setText(words.get((words.size() - 1) / 2));
        }

        int a=0,e=0,i=0,o=0,u=0;
        for (int k = 0; k < text.length(); k++) {
            char ch = text.charAt(k);
            if (inSet(ch, "AaÁá")) a++;
            else if (inSet(ch, "EeÉé")) e++;
            else if (inSet(ch, "IiÍí")) i++;
            else if (inSet(ch, "OoÓó")) o++;
            else if (inSet(ch, "UuÜüÚú")) u++;
        }
        lblA.setText(String.valueOf(a));
        lblE.setText(String.valueOf(e));
        lblI.setText(String.valueOf(i));
        lblO.setText(String.valueOf(o));
        lblU.setText(String.valueOf(u));

        int even = 0, odd = 0;
        for (String w : words) {
            if (w.length() % 2 == 0) even++; else odd++;
        }
        lblPar.setText(String.valueOf(even));
        lblImpar.setText(String.valueOf(odd));

        txtMurcielago.setText(applyMurcielago(text));
    }

    private void clearResults() {
        JLabel[] all = new JLabel[]{lblLongitud, lblTotalPalabras, lblPrimeraLetra, lblUltimaLetra,
            lblLetraCentral, lblPrimeraPalabra, lblPalabraCentral, lblUltimaPalabra, lblPar, lblImpar,
            lblA, lblE, lblI, lblO, lblU};
        for (JLabel l : all) l.setText("-");
        txtMurcielago.setText("");
    }

    private List<String> tokenizeWords(String text) {
        List<String> out = new ArrayList<String>();
        Matcher m = Pattern.compile("\\\\p{L}+").matcher(text);
        while (m.find()) out.add(m.group());
        return out;
    }

    private boolean inSet(char c, String options) {
        for (int i = 0; i < options.length(); i++) {
            if (c == options.charAt(i)) return true;
        }
        return false;
    }

    private String applyMurcielago(String text) {
        Map<Character, Character> map = new HashMap<Character, Character>();
        map.put('m', '0'); map.put('M', '0');
        map.put('u', '1'); map.put('U', '1'); map.put('\\u00FA', '1'); map.put('\\u00DA', '1');
        map.put('r', '2'); map.put('R', '2');
        map.put('c', '3'); map.put('C', '3');
        map.put('i', '4'); map.put('I', '4'); map.put('\\u00ED', '4'); map.put('\\u00CD', '4');
        map.put('e', '5'); map.put('E', '5'); map.put('\\u00E9', '5'); map.put('\\u00C9', '5');
        map.put('l', '6'); map.put('L', '6');
        map.put('a', '7'); map.put('A', '7'); map.put('\\u00E1', '7'); map.put('\\u00C1', '7');
        map.put('g', '8'); map.put('G', '8');
        map.put('o', '9'); map.put('O', '9'); map.put('\\u00F3', '9'); map.put('\\u00D3', '9');

        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            Character rep = map.get(ch);
            sb.append(rep != null ? rep : ch);
        }
        return sb.toString();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() { new TextAnalyzerApp().setVisible(true); }
        });
    }
}
