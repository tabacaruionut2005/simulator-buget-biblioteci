package biblioteca;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;

public class SimulatorBugetBiblioteca extends JFrame {

    // --- PALETĂ DINAMICĂ (LIGHT / DARK MODE) ---
    private static boolean darkMode = false;

    private static Color bgApp() { return darkMode ? new Color(15, 23, 42) : new Color(241, 245, 249); }
    private static Color bgCard() { return darkMode ? new Color(30, 41, 59) : Color.WHITE; }
    private static Color bgSubCard() { return darkMode ? new Color(24, 33, 49) : new Color(248, 250, 252); }
    private static Color bgMapSea() { return darkMode ? new Color(17, 27, 46) : new Color(235, 244, 255); }
    private static Color borderSubtle() { return darkMode ? new Color(51, 65, 85) : new Color(203, 213, 225); }
    private static Color textDark() { return darkMode ? new Color(241, 245, 249) : new Color(15, 23, 42); }
    private static Color textMuted() { return darkMode ? new Color(148, 163, 184) : new Color(100, 116, 139); }
    private static Color gridLine() { return darkMode ? new Color(51, 65, 85) : new Color(226, 232, 240); }

    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color SUCCESS = new Color(22, 163, 74);
    private static final Color SUCCESS_LIGHT = new Color(220, 252, 231);
    private static final Color SUCCESS_DARK_BG = new Color(20, 83, 45);
    private static final Color WARNING = new Color(217, 119, 6);
    private static final Color DANGER = new Color(220, 38, 38);
    private static final Color DANGER_LIGHT = new Color(254, 226, 226);
    private static final Color DANGER_DARK_BG = new Color(127, 29, 29);

    private static final double TINTA_LUNARA_PRIMAR = 10.0;
    private static final String[] LUNI = {"Ian", "Feb", "Mar", "Apr", "Mai", "Iun", "Iul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    private boolean isUpdating = false;
    private int prevSupraveghetori = 0;
    private boolean prevDeficit = false;
    private boolean prevNeconform = false;

    private final NumberFormat nf = NumberFormat.getNumberInstance(new Locale("ro", "RO"));
    private final DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss");

    private CardLayout rootCards;
    private JPanel rootContainer;

    // --- DATE NAȚIONALE & PORTOFOLIU ---
    private final List<RegiuneData> toateJudetele = new ArrayList<>();
    private final List<OrasPortofoliu> portofoliu = new ArrayList<>();
    private OrasPortofoliu orasActiv = null;
    private int scenariuIndex = 0; // 0=Normal, 1=Iarna Severa, 2=Salariu Minim +15%, 3=Anul Lecturii +25%

    // Controale Ecran Național (Președinte)
    private JSpinner spinBugetNational;
    private JComboBox<String> cmbScenariu;
    private JLabel lblNatAlocat;
    private JLabel lblNatRamas;
    private JLabel lblNatCititori;
    private JLabel lblNatCostMediu;
    private HartaRomaniaPanel hartaPanel;
    private DefaultTableModel modelPortofoliu;
    private JTable tabelPortofoliu;
    private TableRowSorter<DefaultTableModel> sorterPortofoliu;
    private GraficComparatieNationalPanel graficComparatieNat;

    // --- CONTROALE ECRAN LOCAL (SIMULATOR JUDEȚ / ORAȘ) ---
    private JLabel lblLocalTitlu;
    private JLabel lblLocalBugetDisponibilNat;
    private JSpinner spinPopulatie;
    private JSpinner spinPenetrarePct;
    private JSpinner spinBugetLocal;
    private JToggleButton btnLimitaBuget;
    private JSpinner spinPlafonMaxLocal;
    private JCheckBox chkCascada;

    private JSpinner spinFizic10, spinFizic50, spinFizic80;
    private JSpinner spinAudio5, spinAudio15, spinAudio30;
    private JToggleButton btnLockFizice;
    private JToggleButton btnLockAudio;

    private JSpinner spinSalBibliotecar;
    private JSpinner spinSalSupraveghetor;
    private JToggleButton btnLockSalarii;

    private JSlider sldSuprafata;
    private JLabel lblSuprafataVal;
    private JToggleButton btnLockSuprafata;

    private JSlider sldUtilitatiPct;
    private JLabel lblUtilitatiPctVal;
    private JToggleButton btnLockUtilitati;

    private JSlider sldBibliotecari;
    private JLabel lblBibliotecariVal;
    private JToggleButton btnLockBibliotecari;

    private JSlider sldGoogleAds;
    private JLabel lblGoogleAdsVal;
    private JLabel lblGoogleAdsStats;
    private JToggleButton btnLockGoogleAds;

    private JLabel lblEcuatieLive;
    private JLabel lblRezultatPrincipal;
    private JLabel lblStatusTinta;

    private JProgressBar barSpatiu;
    private JProgressBar barUtilitati;
    private JProgressBar barPersonal;
    private JProgressBar barBuget;

    private GraficAnualPanel graficCostCititor;
    private GraficAnualPanel graficCheltuieli;
    private GraficAnualPanel graficUtilitati;
    private GraficAnualPanel graficCititori;
    private GraficTreptePanel graficTrepte;
    private GraficSaturatiePanel graficSaturatie;

    private DefaultTableModel tableModelLocal;
    private JTextArea txtLog;

    // --- MODELE DE DATE ---
    private static class RegiuneData {
        final String cod;
        final String nume;
        final int populatie;
        final int potentialPct;
        final double nx;
        final double ny;
        final double radiusFactor;

        RegiuneData(String cod, String nume, int populatie, int potentialPct, double nx, double ny, double radiusFactor) {
            this.cod = cod;
            this.nume = nume;
            this.populatie = populatie;
            this.potentialPct = potentialPct;
            this.nx = nx;
            this.ny = ny;
            this.radiusFactor = radiusFactor;
        }
    }

    private static class OrasPortofoliu implements Serializable {
        private static final long serialVersionUID = 2L;
        String id;
        String nume;
        boolean isCustom;
        double nx, ny;

        int populatie;
        int potentialPct;
        double bugetAlocat;
        boolean limitaActiva = false;
        double plafonMaxim = 1_000_000.0;

        int f10, f50, f80;
        int a5, a15, a30;
        int salBibl = 4200;
        int salSupr = 5800;
        int suprafata;
        int utilitatiPct = 100;
        int bibliotecari;
        int bugetAds;

        transient RezultatSimulare ultimulRezultat;
    }

    private static class SalvareScenariu implements Serializable {
        private static final long serialVersionUID = 1L;
        double bugetNational;
        int scenariuIndex;
        List<OrasPortofoliu> lista;
    }

    private static class RezultatSimulare {
        double[] cheltuieliTotale = new double[12];
        double[] costTermic = new double[12];
        double[] costElectric = new double[12];
        double[] costAdsReal = new double[12];
        int[] clickuriAds = new int[12];
        double[] cpcLunar = new double[12];
        double[] conversieLunaraPct = new double[12];
        int[] cititoriActivi = new int[12];
        int[] cititoriOrganici = new int[12];
        int[] cititoriDinAds = new int[12];
        double[] costPerCititor = new double[12];

        double totalCheltuieliAn;
        double totalAdsCheltuitAn;
        long totalClickuriAn;
        double cpcMediu;
        double conversieMediePct;
        int cititoriMediiLunari;
        double costMediuCititorLuna;

        int populatie;
        double plafonCititoriOras;
        long totalFizice;
        double scorTotalCarti;
        double kSaturatieTotal;
        double capFiliala;
        int nrFilialeCarti;
        int nrFilialePop;
        int nrFiliale;
        int suprafataNec;
        int bibliotecariNec;
        int supraveghetori;
        int scorSpatiu;
        int scorUtilitati;
        int scorPersonal;
    }

    public SimulatorBugetBiblioteca() {
        setTitle("Simulator Buget Biblioteci — Administrația Prezidențială a României");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1500, 920);
        setLocationRelativeTo(null);
        setIconImage(generateAppIcon());

        initDateRomania();
        construiesteInterfata();
    }

    private void construiesteInterfata() {
        rootCards = new CardLayout();
        rootContainer = new JPanel(rootCards);

        JPanel nationalScreen = buildNationalScreen();
        JPanel localScreen = buildLocalScreen();

        rootContainer.add(nationalScreen, "NATIONAL");
        rootContainer.add(localScreen, "LOCAL");

        setContentPane(rootContainer);
        actualizeazaStatisticiNationale();
        if (orasActiv != null) {
            deschideSimulatorLocal(orasActiv);
        } else {
            rootCards.show(rootContainer, "NATIONAL");
        }
    }

    private void schimbaTema(boolean enableDark) {
        darkMode = enableDark;
        try {
            if (darkMode) {
                FlatMacDarkLaf.setup();
            } else {
                FlatMacLightLaf.setup();
            }
            double bugetNatCurent = getBugetNationalTotal();
            int scenCurent = this.scenariuIndex;
            OrasPortofoliu activSalvat = this.orasActiv;
            construiesteInterfata();
            spinBugetNational.setValue(bugetNatCurent);
            cmbScenariu.setSelectedIndex(scenCurent);
            actualizeazaStatisticiNationale();
            if (activSalvat != null) {
                deschideSimulatorLocal(activSalvat);
            }
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private Image generateAppIcon() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(PRIMARY);
        g2.fillRoundRect(4, 4, 56, 56, 16, 16);
        g2.setColor(new Color(0, 43, 127));
        g2.fillRect(14, 14, 12, 5);
        g2.setColor(new Color(252, 209, 22));
        g2.fillRect(26, 14, 12, 5);
        g2.setColor(new Color(206, 17, 38));
        g2.fillRect(38, 14, 12, 5);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(14, 23, 17, 26, 4, 4);
        g2.fillRoundRect(33, 23, 17, 26, 4, 4);
        g2.dispose();
        return img;
    }

    private void initDateRomania() {
        toateJudetele.add(new RegiuneData("SM", "Satu Mare", 330_600, 13, 0.23, 0.14, 1.0));
        toateJudetele.add(new RegiuneData("MM", "Maramureș", 452_400, 13, 0.34, 0.15, 1.15));
        toateJudetele.add(new RegiuneData("SV", "Suceava", 642_500, 14, 0.50, 0.17, 1.25));
        toateJudetele.add(new RegiuneData("BT", "Botoșani", 392_800, 13, 0.61, 0.13, 1.0));
        toateJudetele.add(new RegiuneData("BH", "Bihor (Oradea)", 551_200, 15, 0.17, 0.28, 1.2));
        toateJudetele.add(new RegiuneData("SJ", "Sălaj", 212_200, 13, 0.27, 0.25, 0.9));
        toateJudetele.add(new RegiuneData("BN", "Bistrița-Năsăud", 295_900, 13, 0.40, 0.25, 1.0));
        toateJudetele.add(new RegiuneData("IS", "Iași", 760_700, 19, 0.67, 0.27, 1.15));
        toateJudetele.add(new RegiuneData("NT", "Neamț", 454_200, 13, 0.56, 0.29, 1.05));
        toateJudetele.add(new RegiuneData("CJ", "Cluj (Cluj-Napoca)", 679_100, 20, 0.32, 0.34, 1.15));
        toateJudetele.add(new RegiuneData("MS", "Mureș (Tg. Mureș)", 518_100, 15, 0.43, 0.37, 1.1));
        toateJudetele.add(new RegiuneData("HR", "Harghita", 291_900, 13, 0.52, 0.38, 1.05));
        toateJudetele.add(new RegiuneData("BC", "Bacău", 601_300, 14, 0.63, 0.39, 1.1));
        toateJudetele.add(new RegiuneData("VS", "Vaslui", 374_700, 12, 0.72, 0.38, 1.0));
        toateJudetele.add(new RegiuneData("AR", "Arad", 410_100, 14, 0.14, 0.42, 1.15));
        toateJudetele.add(new RegiuneData("AB", "Alba", 325_900, 14, 0.33, 0.45, 1.05));
        toateJudetele.add(new RegiuneData("SB", "Sibiu", 388_300, 17, 0.41, 0.49, 1.0));
        toateJudetele.add(new RegiuneData("BV", "Brașov", 546_600, 18, 0.50, 0.50, 1.05));
        toateJudetele.add(new RegiuneData("CV", "Covasna", 200_000, 13, 0.57, 0.48, 0.9));
        toateJudetele.add(new RegiuneData("VN", "Vrancea", 335_300, 13, 0.65, 0.51, 0.95));
        toateJudetele.add(new RegiuneData("GL", "Galați", 496_800, 15, 0.73, 0.53, 0.95));
        toateJudetele.add(new RegiuneData("TM", "Timiș (Timișoara)", 650_500, 19, 0.11, 0.55, 1.25));
        toateJudetele.add(new RegiuneData("HD", "Hunedoara", 361_600, 13, 0.25, 0.54, 1.15));
        toateJudetele.add(new RegiuneData("CS", "Caraș-Severin", 246_500, 13, 0.17, 0.66, 1.15));
        toateJudetele.add(new RegiuneData("GJ", "Gorj", 314_600, 13, 0.29, 0.66, 1.0));
        toateJudetele.add(new RegiuneData("VL", "Vâlcea", 341_800, 13, 0.38, 0.64, 1.0));
        toateJudetele.add(new RegiuneData("AG", "Argeș (Pitești)", 569_900, 15, 0.46, 0.63, 1.1));
        toateJudetele.add(new RegiuneData("DB", "Dâmbovița", 479_400, 13, 0.52, 0.65, 0.95));
        toateJudetele.add(new RegiuneData("PH", "Prahova (Ploiești)", 695_100, 15, 0.58, 0.62, 1.05));
        toateJudetele.add(new RegiuneData("BZ", "Buzău", 404_900, 13, 0.65, 0.61, 1.05));
        toateJudetele.add(new RegiuneData("BR", "Brăila", 281_400, 13, 0.73, 0.63, 0.95));
        toateJudetele.add(new RegiuneData("TL", "Tulcea", 193_300, 13, 0.84, 0.66, 1.2));
        toateJudetele.add(new RegiuneData("MH", "Mehedinți", 234_300, 12, 0.23, 0.76, 0.95));
        toateJudetele.add(new RegiuneData("DJ", "Dolj (Craiova)", 599_400, 16, 0.32, 0.80, 1.15));
        toateJudetele.add(new RegiuneData("OT", "Olt", 383_200, 13, 0.41, 0.78, 1.0));
        toateJudetele.add(new RegiuneData("TR", "Teleorman", 323_500, 12, 0.49, 0.81, 1.0));
        toateJudetele.add(new RegiuneData("GR", "Giurgiu", 262_000, 12, 0.55, 0.79, 0.9));
        toateJudetele.add(new RegiuneData("IF", "Ilfov", 542_700, 16, 0.60, 0.71, 0.85));
        toateJudetele.add(new RegiuneData("B", "București (Capitală)", 1_716_900, 22, 0.58, 0.75, 0.95));
        toateJudetele.add(new RegiuneData("CL", "Călărași", 283_400, 12, 0.67, 0.77, 1.0));
        toateJudetele.add(new RegiuneData("IL", "Ialomița", 250_800, 12, 0.68, 0.70, 0.95));
        toateJudetele.add(new RegiuneData("CT", "Constanța", 655_900, 16, 0.80, 0.78, 1.15));
    }

    // =========================================================================
    // ECRAN 1: ADMINISTRAȚIA PREZIDENȚIALĂ (HARTĂ ROMÂNIA + TABEL PORTOFOLIU)
    // =========================================================================
    private JPanel buildNationalScreen() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(bgApp());
        panel.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel headerWrapper = new JPanel(new BorderLayout(8, 8));
        headerWrapper.setOpaque(false);

        JPanel topBar = createCardPanel(new BorderLayout(12, 6));
        topBar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        JLabel lblMainTitle = new JLabel("Administrația Prezidențială — Bugetul Național al Bibliotecilor");
        lblMainTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblMainTitle.setForeground(textDark());
        JLabel lblSub = new JLabel("Selectează județe de pe harta României sau adaugă orașe custom pentru alocarea bugetului și optimizare.");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(textMuted());
        titleBox.add(lblMainTitle);
        titleBox.add(lblSub);
        topBar.add(titleBox, BorderLayout.WEST);

        JPanel budgetControl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        budgetControl.setOpaque(false);

        JLabel lblScen = new JLabel("Context:");
        lblScen.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblScen.setForeground(textDark());
        cmbScenariu = new JComboBox<>(new String[]{
                "Normal (Standard)",
                "Iarnă Severă (+35% căldură)",
                "Salariu Minim (+15% salarii)",
                "Anul Lecturii (+25% cititori)"
        });
        cmbScenariu.setSelectedIndex(scenariuIndex);
        cmbScenariu.setPreferredSize(new Dimension(195, 30));
        cmbScenariu.addActionListener(e -> {
            scenariuIndex = cmbScenariu.getSelectedIndex();
            recalculeazaToateDinPortofoliu();
            actualizeazaStatisticiNationale();
        });

        JLabel lblB = new JLabel("Buget Național (lei/an):");
        lblB.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblB.setForeground(textDark());

        spinBugetNational = new JSpinner(new SpinnerNumberModel(600_000_000.0, 1_000_000.0, 50_000_000_000.0, 10_000_000.0));
        spinBugetNational.setEditor(new JSpinner.NumberEditor(spinBugetNational, "#,##0"));
        spinBugetNational.setPreferredSize(new Dimension(165, 30));
        spinBugetNational.setFont(new Font("SansSerif", Font.BOLD, 12));
        spinBugetNational.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        spinBugetNational.addChangeListener(e -> actualizeazaStatisticiNationale());

        JButton btnSave = createModernButton("💾 Salvează", new Color(71, 85, 105), Color.WHITE);
        btnSave.setToolTipText("Salvează portofoliul și setările într-un fișier (.sim)");
        btnSave.addActionListener(e -> salveazaScenariuInFisier());

        JButton btnLoad = createModernButton("📂 Încarcă", new Color(71, 85, 105), Color.WHITE);
        btnLoad.setToolTipText("Încarcă un scenariu salvat anterior");
        btnLoad.addActionListener(e -> incarcaScenariuDinFisier());

        JToggleButton btnTheme = new JToggleButton(darkMode ? "☀️ Light" : "🌙 Dark", darkMode);
        btnTheme.setFocusPainted(false);
        btnTheme.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTheme.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTheme.putClientProperty(FlatClientProperties.STYLE, "arc: 999; margin: 5,10,5,10");
        btnTheme.addActionListener(e -> schimbaTema(btnTheme.isSelected()));

        budgetControl.add(lblScen);
        budgetControl.add(cmbScenariu);
        budgetControl.add(lblB);
        budgetControl.add(spinBugetNational);
        budgetControl.add(btnSave);
        budgetControl.add(btnLoad);
        budgetControl.add(btnTheme);
        topBar.add(budgetControl, BorderLayout.EAST);

        headerWrapper.add(topBar, BorderLayout.NORTH);

        // 4 Carduri KPI Naționale
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 10, 0));
        kpiGrid.setOpaque(false);

        lblNatAlocat = new JLabel("0 lei");
        lblNatRamas = new JLabel("600.000.000 lei");
        lblNatCititori = new JLabel("0 cititori/lună");
        lblNatCostMediu = new JLabel("— lei/cititor/lună");

        kpiGrid.add(createKpiCard("BUGET ALOCAT PORTOFOLIU", lblNatAlocat, PRIMARY));
        kpiGrid.add(createKpiCard("BUGET NAȚIONAL RĂMAS", lblNatRamas, SUCCESS));
        kpiGrid.add(createKpiCard("TOTAL CITITORI ACTIVI / LUNĂ", lblNatCititori, new Color(124, 58, 237)));
        kpiGrid.add(createKpiCard("COST MEDIU NAȚIONAL (ȚINTĂ ≤ 10)", lblNatCostMediu, WARNING));

        headerWrapper.add(kpiGrid, BorderLayout.CENTER);
        panel.add(headerWrapper, BorderLayout.NORTH);

        // TabbedPane: Tab 1 = Harta României | Tab 2 = Tabel Portofoliu & Statistici
        JTabbedPane mainTabs = new JTabbedPane();
        mainTabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        mainTabs.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_HEIGHT, 34);

        // --- TAB 1: HARTA ROMÂNIEI ---
        JPanel mapTab = new JPanel(new BorderLayout(10, 10));
        mapTab.setBackground(bgApp());
        mapTab.setBorder(new EmptyBorder(8, 4, 4, 4));

        JPanel mapToolbar = createCardPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JButton btnAddCustom = createModernButton("+ Adaugă Oraș Custom", PRIMARY, Color.WHITE);
        JButton btnAddAll = createModernButton("+ Adaugă Toate Județele (42)", new Color(15, 118, 110), Color.WHITE);
        JButton btnOptAllMap = createModernButton("⚡ Optimizează Toate Adăugate", new Color(124, 58, 237), Color.WHITE);
        JButton btnRecupExcedent = createModernButton("↩ Recuperează Excedentul", new Color(234, 88, 12), Color.WHITE);
        JButton btnClearAll = createModernButton("Golește Portofoliul", DANGER, Color.WHITE);

        btnAddCustom.addActionListener(e -> dialogAdaugaOrasCustom());
        btnAddAll.addActionListener(e -> adaugaToateJudetele());
        btnOptAllMap.addActionListener(e -> optimizeazaToateDinPortofoliu());
        btnRecupExcedent.addActionListener(e -> recupereazaExcedentul());
        btnClearAll.addActionListener(e -> {
            portofoliu.clear();
            actualizeazaStatisticiNationale();
        });

        mapToolbar.add(btnAddCustom);
        mapToolbar.add(btnAddAll);
        mapToolbar.add(btnOptAllMap);
        mapToolbar.add(btnRecupExcedent);
        mapToolbar.add(btnClearAll);

        mapTab.add(mapToolbar, BorderLayout.NORTH);

        hartaPanel = new HartaRomaniaPanel();
        JPanel mapCard = createCardPanel(new BorderLayout());
        mapCard.add(hartaPanel, BorderLayout.CENTER);

        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 7));
        legendPanel.setBackground(bgSubCard());
        legendPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, borderSubtle()));
        legendPanel.add(createLegendItem(darkMode ? new Color(51, 65, 85) : new Color(226, 232, 240), "Neînrolat (Click pentru a adăuga)"));
        legendPanel.add(createLegendItem(SUCCESS, "În portofoliu — Conform (≤ 10 lei/cititor)"));
        legendPanel.add(createLegendItem(DANGER, "În portofoliu — Neconform / Deficit (> 10 lei)"));
        legendPanel.add(createLegendItem(new Color(124, 58, 237), "Oraș Custom adăugat"));
        mapCard.add(legendPanel, BorderLayout.SOUTH);

        mapTab.add(mapCard, BorderLayout.CENTER);
        mainTabs.addTab("  1. Harta Interactivă a României  ", mapTab);

        // --- TAB 2: TABEL PORTOFOLIU & STATISTICI ---
        JPanel tableTab = new JPanel(new BorderLayout(10, 10));
        tableTab.setBackground(bgApp());
        tableTab.setBorder(new EmptyBorder(8, 4, 4, 4));

        JPanel tableToolbar = createCardPanel(new BorderLayout(10, 6));
        tableToolbar.setBorder(new EmptyBorder(6, 10, 6, 10));

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        leftActions.setOpaque(false);
        JButton btnEditSelected = createModernButton("Deschide Simulatorul Selectat", PRIMARY, Color.WHITE);
        JButton btnOptSelected = createModernButton("⚡ Optimizează Selectat", new Color(14, 165, 233), Color.WHITE);
        JButton btnOptAllTab = createModernButton("⚡ Optimizează Toate Adăugate", new Color(124, 58, 237), Color.WHITE);
        JButton btnRemoveSelected = createModernButton("Scoate din Portofoliu", DANGER, Color.WHITE);
        JButton btnExportCsv = createModernButton("📊 Exportă Raport CSV", new Color(15, 118, 110), Color.WHITE);

        btnEditSelected.addActionListener(e -> deschideSelectatDinTabel());
        btnOptSelected.addActionListener(e -> optimizeazaSelectatDinTabel());
        btnOptAllTab.addActionListener(e -> optimizeazaToateDinPortofoliu());
        btnRemoveSelected.addActionListener(e -> scoateSelectatDinTabel());
        btnExportCsv.addActionListener(e -> exportaRaportCsv());

        leftActions.add(btnEditSelected);
        leftActions.add(btnOptSelected);
        leftActions.add(btnOptAllTab);
        leftActions.add(btnRemoveSelected);
        leftActions.add(btnExportCsv);
        tableToolbar.add(leftActions, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        searchPanel.setOpaque(false);
        JTextField txtSearch = new JTextField(16);
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Caută județ sau oraș...");
        txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 999");
        txtSearch.setPreferredSize(new Dimension(200, 30));
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                String q = txtSearch.getText().trim();
                if (q.isEmpty()) {
                    sorterPortofoliu.setRowFilter(null);
                } else {
                    sorterPortofoliu.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(q), 0, 9));
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { filter(); }
            @Override public void removeUpdate(DocumentEvent e) { filter(); }
            @Override public void changedUpdate(DocumentEvent e) { filter(); }
        });
        searchPanel.add(txtSearch);
        tableToolbar.add(searchPanel, BorderLayout.EAST);

        tableTab.add(tableToolbar, BorderLayout.NORTH);

        String[] cols = {
                "Județ / Oraș", "Populație", "Buget Alocat (lei)",
                "Plafon Max", "Cheltuieli Reale (lei)", "Sold Rămas (lei)",
                "Cititori / Lună", "Filiale", "Cost / Cititor / Lună", "Status"
        };
        modelPortofoliu = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelPortofoliu = new JTable(modelPortofoliu);
        tabelPortofoliu.setRowHeight(29);
        tabelPortofoliu.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabelPortofoliu.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabelPortofoliu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelPortofoliu.setShowHorizontalLines(true);
        sorterPortofoliu = new TableRowSorter<>(modelPortofoliu);
        tabelPortofoliu.setRowSorter(sorterPortofoliu);

        tabelPortofoliu.getColumnModel().getColumn(9).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                String text = String.valueOf(value);
                if (!isSelected) {
                    if (text.contains("CONFORM") && !text.contains("NECONFORM")) {
                        lbl.setBackground(darkMode ? SUCCESS_DARK_BG : SUCCESS_LIGHT);
                        lbl.setForeground(darkMode ? new Color(134, 239, 172) : SUCCESS);
                    } else {
                        lbl.setBackground(darkMode ? DANGER_DARK_BG : DANGER_LIGHT);
                        lbl.setForeground(darkMode ? new Color(252, 165, 165) : DANGER);
                    }
                }
                return lbl;
            }
        });

        tabelPortofoliu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    deschideSelectatDinTabel();
                }
            }
        });

        JSplitPane tableAndChartSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        tableAndChartSplit.setResizeWeight(0.66);
        tableAndChartSplit.setBorder(null);

        JScrollPane scrollTabel = new JScrollPane(tabelPortofoliu);
        scrollTabel.setBorder(new LineBorder(borderSubtle(), 1, true));
        tableAndChartSplit.setTopComponent(scrollTabel);

        graficComparatieNat = new GraficComparatieNationalPanel();
        JPanel chartCard = wrapGraph("Comparație Cost / Cititor / Lună în Portofoliu (Prag țintă: 10,00 lei)", graficComparatieNat);
        chartCard.setPreferredSize(new Dimension(0, 190));
        tableAndChartSplit.setBottomComponent(chartCard);

        tableTab.add(tableAndChartSplit, BorderLayout.CENTER);

        mainTabs.addTab("  2. Portofoliu Localități & Statistici Naționale  ", tableTab);
        panel.add(mainTabs, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = createCardPanel(new BorderLayout(4, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                new EmptyBorder(8, 12, 8, 12)
        ));
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblTitle.setForeground(textMuted());
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        valueLabel.setForeground(textDark());
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createLegendItem(Color color, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JPanel dot = new JPanel();
        dot.setPreferredSize(new Dimension(14, 14));
        dot.setBackground(color);
        dot.putClientProperty(FlatClientProperties.STYLE, "arc: 4");
        dot.setBorder(new LineBorder(borderSubtle(), 1));
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setForeground(textDark());
        p.add(dot);
        p.add(lbl);
        return p;
    }

    // --- SALVARE / ÎNCĂRCARE / EXPORT CSV ---

    private void salveazaScenariuInFisier() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Salvează Scenariu Bugetar");
        fc.setFileFilter(new FileNameExtensionFilter("Fișier Scenariu Simulator (*.sim)", "sim"));
        fc.setSelectedFile(new File("scenariu_buget_romania.sim"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            if (!f.getName().toLowerCase().endsWith(".sim")) {
                f = new File(f.getAbsolutePath() + ".sim");
            }
            SalvareScenariu s = new SalvareScenariu();
            s.bugetNational = getBugetNationalTotal();
            s.scenariuIndex = this.scenariuIndex;
            s.lista = new ArrayList<>(portofoliu);
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(f))) {
                oos.writeObject(s);
                JOptionPane.showMessageDialog(this, "Scenariul a fost salvat în:\n" + f.getAbsolutePath(), "Salvare Reușită", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Eroare la salvare: " + ex.getMessage(), "Eroare", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void incarcaScenariuDinFisier() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Încarcă Scenariu Bugetar");
        fc.setFileFilter(new FileNameExtensionFilter("Fișier Scenariu Simulator (*.sim)", "sim"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fc.getSelectedFile()))) {
                SalvareScenariu s = (SalvareScenariu) ois.readObject();
                spinBugetNational.setValue(s.bugetNational);
                this.scenariuIndex = s.scenariuIndex;
                cmbScenariu.setSelectedIndex(s.scenariuIndex);
                portofoliu.clear();
                portofoliu.addAll(s.lista);
                recalculeazaToateDinPortofoliu();
                actualizeazaStatisticiNationale();
                JOptionPane.showMessageDialog(this, "Scenariul a fost încărcat cu succes (" + portofoliu.size() + " unități).", "Încărcare Reușită", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Fișier invalid sau corupt: " + ex.getMessage(), "Eroare", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportaRaportCsv() {
        if (portofoliu.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Portofoliul este gol — adaugă cel puțin o localitate înainte de export.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Exportă Raport Național CSV (Excel)");
        fc.setFileFilter(new FileNameExtensionFilter("Fișier CSV (*.csv)", "csv"));
        fc.setSelectedFile(new File("raport_buget_biblioteci.csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            if (!f.getName().toLowerCase().endsWith(".csv")) {
                f = new File(f.getAbsolutePath() + ".csv");
            }
            try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8)) {
                w.write('\uFEFF'); // BOM pentru diacritice în Excel
                w.write("Judet / Oras;Populatie;Buget Alocat (lei);Plafon Max (lei);Cheltuieli Reale (lei);Sold Ramas (lei);Cititori Medii/Luna;Filiale;Cost/Cititor/Luna (lei);Status\n");
                for (OrasPortofoliu o : portofoliu) {
                    RezultatSimulare r = o.ultimulRezultat;
                    double sold = o.bugetAlocat - r.totalCheltuieliAn;
                    boolean ok = sold >= 0 && r.costMediuCititorLuna <= TINTA_LUNARA_PRIMAR;
                    String plafonStr = o.limitaActiva ? String.valueOf(Math.round(o.plafonMaxim)) : "Nelimitat";
                    String status = ok ? "CONFORM" : (sold < 0 ? "DEFICIT BUGET" : "NECONFORM (>10 lei)");
                    w.write(String.format(Locale.US, "\"%s\";%d;%.0f;%s;%.0f;%.0f;%d;%d;%.2f;\"%s\"\n",
                            o.nume + (o.isCustom ? " [Custom]" : ""), o.populatie,
                            o.bugetAlocat, plafonStr, r.totalCheltuieliAn, sold,
                            r.cititoriMediiLunari, r.nrFiliale, r.costMediuCititorLuna, status));
                }
                JOptionPane.showMessageDialog(this, "Raportul CSV a fost exportat în:\n" + f.getAbsolutePath(), "Export Reușit", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Eroare la export CSV: " + ex.getMessage(), "Eroare", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // --- ACȚIUNI PORTOFOLIU NAȚIONAL ---

    private double getBugetNationalTotal() {
        return ((Number) spinBugetNational.getValue()).doubleValue();
    }

    private double getBugetTotalAlocat() {
        double sum = 0;
        for (OrasPortofoliu o : portofoliu) {
            sum += o.bugetAlocat;
        }
        return sum;
    }

    private double calculeazaAlocareSugerata(int populatie) {
        double totalNat = getBugetNationalTotal();
        double ramas = Math.max(0, totalNat - getBugetTotalAlocat());
        double sugerat = Math.max(150_000.0, populatie * 16.0);
        return Math.min(ramas, sugerat);
    }

    private OrasPortofoliu gasesteInPortofoliu(String id) {
        for (OrasPortofoliu o : portofoliu) {
            if (o.id.equals(id)) return o;
        }
        return null;
    }

    private void activeazaSiDeschideRegiune(RegiuneData reg) {
        OrasPortofoliu existent = gasesteInPortofoliu(reg.cod);
        if (existent == null) {
            double alocare = calculeazaAlocareSugerata(reg.populatie);
            if (alocare < 50_000) {
                JOptionPane.showMessageDialog(this,
                        "Bugetul național rămas este insuficient pentru a adăuga " + reg.nume + "!\n" +
                        "Mărește Bugetul Național Total sau recuperează excedentul altor județe.",
                        "Buget Național Epuziat", JOptionPane.WARNING_MESSAGE);
                return;
            }
            existent = creeazaSiOptimizeazaOras(reg.cod, reg.nume, false, reg.nx, reg.ny, reg.populatie, reg.potentialPct, alocare);
            portofoliu.add(existent);
            actualizeazaStatisticiNationale();
        }
        deschideSimulatorLocal(existent);
    }

    private OrasPortofoliu creeazaSiOptimizeazaOras(String id, String nume, boolean isCustom,
                                                    double nx, double ny, int populatie, int potentialPct, double bugetAlocat) {
        OrasPortofoliu o = new OrasPortofoliu();
        o.id = id;
        o.nume = nume;
        o.isCustom = isCustom;
        o.nx = nx;
        o.ny = ny;
        o.populatie = populatie;
        o.potentialPct = potentialPct;
        o.bugetAlocat = bugetAlocat;
        o.limitaActiva = false;
        o.plafonMaxim = Math.max(200_000.0, bugetAlocat * 1.25);

        double factor = Math.max(0.2, populatie / 50000.0);
        o.f10 = (int) Math.round(1200 * factor);
        o.f50 = (int) Math.round(1600 * factor);
        o.f80 = (int) Math.round(500 * factor);
        o.a5 = (int) Math.round(900 * factor);
        o.a15 = (int) Math.round(700 * factor);
        o.a30 = (int) Math.round(350 * factor);
        o.salBibl = 4200;
        o.salSupr = 5800;
        o.utilitatiPct = 100;
        o.bugetAds = (int) Math.round(25000 * factor);

        int nrFil = Math.max(calculeazaFilialeCarti(o.f10 + o.f50 + o.f80, populatie), calculeazaFilialePopulatie(populatie));
        o.suprafata = calculeazaSuprafataNecesara(o.f10 + o.f50 + o.f80, nrFil);
        o.bibliotecari = calculeazaBibliotecariNecesari(o.f10 + o.f50 + o.f80, nrFil, (int) (populatie * 0.08));

        ruleazaOptimizarePeObiect(o);
        return o;
    }

    private void dialogAdaugaOrasCustom() {
        JTextField txtNume = new JTextField("Oraș Custom " + (portofoliu.size() + 1));
        JSpinner spPop = new JSpinner(new SpinnerNumberModel(45_000, 1_000, 50_000_000, 5_000));
        JSpinner spPot = new JSpinner(new SpinnerNumberModel(14, 3, 25, 1));
        double sugestie = Math.max(100_000.0, calculeazaAlocareSugerata(45_000));
        JSpinner spBuget = new JSpinner(new SpinnerNumberModel(sugestie, 50_000.0, 5_000_000_000.0, 50_000.0));
        spBuget.setEditor(new JSpinner.NumberEditor(spBuget, "#,##0"));
        JCheckBox chkLim = new JCheckBox("Impune plafon maxim egal cu bugetul alocat", false);

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("Nume oraș:")); form.add(txtNume);
        form.add(new JLabel("Populație:")); form.add(spPop);
        form.add(new JLabel("Potențial cititori (%):")); form.add(spPot);
        form.add(new JLabel("Buget alocat (lei/an):")); form.add(spBuget);
        form.add(new JLabel("Restricție buget:")); form.add(chkLim);

        int res = JOptionPane.showConfirmDialog(this, form, "Adaugă Oraș Custom în Portofoliu", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String nume = txtNume.getText().trim();
            if (nume.isEmpty()) nume = "Oraș Custom";
            int pop = ((Number) spPop.getValue()).intValue();
            int pot = ((Number) spPot.getValue()).intValue();
            double bug = ((Number) spBuget.getValue()).doubleValue();

            double ramas = getBugetNationalTotal() - getBugetTotalAlocat();
            if (bug > ramas) {
                JOptionPane.showMessageDialog(this,
                        "Bugetul alocat (" + nf.format(bug) + " lei) depășește bugetul național rămas (" + nf.format(ramas) + " lei)!",
                        "Fonduri Insuficiente", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Random rnd = new Random(nume.hashCode() + System.currentTimeMillis());
            double nx = 0.25 + rnd.nextDouble() * 0.45;
            double ny = 0.25 + rnd.nextDouble() * 0.45;

            OrasPortofoliu custom = creeazaSiOptimizeazaOras("CUST_" + System.nanoTime(), nume, true, nx, ny, pop, pot, bug);
            if (chkLim.isSelected()) {
                custom.limitaActiva = true;
                custom.plafonMaxim = bug;
            }
            portofoliu.add(custom);
            actualizeazaStatisticiNationale();
            deschideSimulatorLocal(custom);
        }
    }

    private void adaugaToateJudetele() {
        double totalNat = getBugetNationalTotal();
        double alocatDeja = getBugetTotalAlocat();
        double ramas = Math.max(0, totalNat - alocatDeja);

        List<RegiuneData> lipsa = new ArrayList<>();
        long popLipsa = 0;
        for (RegiuneData r : toateJudetele) {
            if (gasesteInPortofoliu(r.cod) == null) {
                lipsa.add(r);
                popLipsa += r.populatie;
            }
        }

        if (lipsa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Toate cele 42 de județe/București sunt deja adăugate în portofoliu.");
            return;
        }
        if (ramas < lipsa.size() * 50_000.0) {
            JOptionPane.showMessageDialog(this,
                    "Bugetul național rămas (" + nf.format(ramas) + " lei) este prea mic pentru a acoperi toate județele rămase.",
                    "Buget Insuficient", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (RegiuneData r : lipsa) {
            double cota = ramas * ((double) r.populatie / popLipsa);
            OrasPortofoliu o = creeazaSiOptimizeazaOras(r.cod, r.nume, false, r.nx, r.ny, r.populatie, r.potentialPct, Math.floor(cota));
            portofoliu.add(o);
        }
        actualizeazaStatisticiNationale();
    }

    private void recupereazaExcedentul() {
        double recuperat = 0;
        for (OrasPortofoliu o : portofoliu) {
            if (o.ultimulRezultat != null && o.bugetAlocat > o.ultimulRezultat.totalCheltuieliAn) {
                double diff = o.bugetAlocat - Math.ceil(o.ultimulRezultat.totalCheltuieliAn);
                if (diff > 0) {
                    o.bugetAlocat -= diff;
                    recuperat += diff;
                }
            }
        }
        actualizeazaStatisticiNationale();
        JOptionPane.showMessageDialog(this,
                "S-au recuperat " + nf.format(recuperat) + " lei necheltuiți înapoi în Bugetul Național Rămas!",
                "Excedent Recuperat", JOptionPane.INFORMATION_MESSAGE);
    }

    private void optimizeazaToateDinPortofoliu() {
        if (portofoliu.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nu ai adăugat încă niciun județ sau oraș în portofoliu.");
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        for (OrasPortofoliu o : portofoliu) {
            ruleazaOptimizarePeObiect(o);
        }
        setCursor(Cursor.getDefaultCursor());
        actualizeazaStatisticiNationale();
        JOptionPane.showMessageDialog(this,
                "Optimizarea a fost rulată pentru toate cele " + portofoliu.size() + " unități din portofoliu (respectând plafoanele impuse)!",
                "Optimizare Națională Finalizată", JOptionPane.INFORMATION_MESSAGE);
    }

    private void recalculeazaToateDinPortofoliu() {
        for (OrasPortofoliu o : portofoliu) {
            o.ultimulRezultat = simuleazaPentruParametri(o.populatie, o.potentialPct, o.f10, o.f50, o.f80,
                    o.a5, o.a15, o.a30, o.suprafata, o.utilitatiPct, o.bibliotecari, o.salBibl, o.salSupr, o.bugetAds);
        }
    }

    private void deschideSelectatDinTabel() {
        int viewRow = tabelPortofoliu.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Selectează un rând din tabel mai întâi.");
            return;
        }
        int modelRow = tabelPortofoliu.convertRowIndexToModel(viewRow);
        deschideSimulatorLocal(portofoliu.get(modelRow));
    }

    private void optimizeazaSelectatDinTabel() {
        int viewRow = tabelPortofoliu.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Selectează un rând din tabel mai întâi.");
            return;
        }
        int modelRow = tabelPortofoliu.convertRowIndexToModel(viewRow);
        OrasPortofoliu o = portofoliu.get(modelRow);
        ruleazaOptimizarePeObiect(o);
        actualizeazaStatisticiNationale();
    }

    private void scoateSelectatDinTabel() {
        int viewRow = tabelPortofoliu.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Selectează un rând din tabel pentru a-l elimina.");
            return;
        }
        int modelRow = tabelPortofoliu.convertRowIndexToModel(viewRow);
        portofoliu.remove(modelRow);
        actualizeazaStatisticiNationale();
    }

    private void actualizeazaStatisticiNationale() {
        double totalNat = getBugetNationalTotal();
        double alocat = getBugetTotalAlocat();
        double ramas = totalNat - alocat;

        long totalCititori = 0;
        double totalCheltuit = 0;

        modelPortofoliu.setRowCount(0);
        for (OrasPortofoliu o : portofoliu) {
            RezultatSimulare r = o.ultimulRezultat;
            if (r == null) {
                r = simuleazaPentruParametri(o.populatie, o.potentialPct, o.f10, o.f50, o.f80,
                        o.a5, o.a15, o.a30, o.suprafata, o.utilitatiPct, o.bibliotecari, o.salBibl, o.salSupr, o.bugetAds);
                o.ultimulRezultat = r;
            }
            totalCititori += r.cititoriMediiLunari;
            totalCheltuit += r.totalCheltuieliAn;

            double bugetEfectiv = o.limitaActiva ? Math.min(o.bugetAlocat, o.plafonMaxim) : o.bugetAlocat;
            double sold = bugetEfectiv - r.totalCheltuieliAn;
            boolean pestePlafon = o.limitaActiva && (o.bugetAlocat > o.plafonMaxim || r.totalCheltuieliAn > o.plafonMaxim);
            boolean ok = sold >= 0 && !pestePlafon && r.costMediuCititorLuna <= TINTA_LUNARA_PRIMAR;

            String statusStr;
            if (ok) {
                statusStr = "CONFORM (≤10 lei)";
            } else if (pestePlafon) {
                statusStr = "DEPĂȘIRE PLAFON";
            } else if (sold < 0) {
                statusStr = "DEFICIT BUGET";
            } else {
                statusStr = "NECONFORM (>10 lei)";
            }

            modelPortofoliu.addRow(new Object[]{
                    o.nume + (o.isCustom ? " [Custom]" : ""),
                    nf.format(o.populatie),
                    nf.format(Math.round(o.bugetAlocat)),
                    o.limitaActiva ? "🔒 " + nf.format(Math.round(o.plafonMaxim)) : "Nelimitat",
                    nf.format(Math.round(r.totalCheltuieliAn)),
                    nf.format(Math.round(sold)),
                    nf.format(r.cititoriMediiLunari),
                    r.nrFiliale + " fil.",
                    String.format("%.2f lei", r.costMediuCititorLuna),
                    statusStr
            });
        }

        lblNatAlocat.setText(nf.format(Math.round(alocat)) + " lei");
        lblNatRamas.setText(nf.format(Math.round(ramas)) + " lei");
        lblNatRamas.setForeground(ramas < 0 ? DANGER : SUCCESS);
        lblNatCititori.setText(nf.format(totalCititori) + " cititori/lună");

        if (totalCititori > 0) {
            double costMediuNat = (totalCheltuit / totalCititori) / 12.0;
            lblNatCostMediu.setText(String.format("%.2f lei/cititor/lună", costMediuNat));
            lblNatCostMediu.setForeground(costMediuNat <= TINTA_LUNARA_PRIMAR ? SUCCESS : DANGER);
        } else {
            lblNatCostMediu.setText("— lei/cititor/lună");
            lblNatCostMediu.setForeground(textMuted());
        }

        if (hartaPanel != null) hartaPanel.repaint();
        if (graficComparatieNat != null) graficComparatieNat.repaint();
    }

    // =========================================================================
    // HARTA INTERACTIVĂ A ROMÂNIEI (42 REGIUNI + GRANIȚE)
    // =========================================================================
    private class HartaRomaniaPanel extends JPanel {
        private RegiuneData hoveredRegiune = null;
        private OrasPortofoliu hoveredCustom = null;
        private final Map<String, Path2D> poligoaneJudete = new LinkedHashMap<>();
        private Path2D conturRomania;
        private int lastW = -1, lastH = -1;

        public HartaRomaniaPanel() {
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    RegiuneData foundReg = null;
                    for (RegiuneData r : toateJudetele) {
                        Path2D poly = poligoaneJudete.get(r.cod);
                        if (poly != null && poly.contains(e.getPoint())) {
                            foundReg = r;
                            break;
                        }
                    }

                    OrasPortofoliu foundCust = null;
                    int[] mapBox = getMapBounds();
                    for (OrasPortofoliu o : portofoliu) {
                        if (o.isCustom) {
                            double px = mapBox[0] + o.nx * mapBox[2];
                            double py = mapBox[1] + o.ny * mapBox[3];
                            if (Point.distance(e.getX(), e.getY(), px, py) <= 13) {
                                foundCust = o;
                                break;
                            }
                        }
                    }

                    if (foundReg != hoveredRegiune || foundCust != hoveredCustom) {
                        hoveredRegiune = foundReg;
                        hoveredCustom = foundCust;
                        setCursor((foundReg != null || foundCust != null)
                                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                                : Cursor.getDefaultCursor());
                        repaint();
                    }
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (hoveredCustom != null) {
                        deschideSimulatorLocal(hoveredCustom);
                    } else if (hoveredRegiune != null) {
                        activeazaSiDeschideRegiune(hoveredRegiune);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hoveredRegiune = null;
                    hoveredCustom = null;
                    repaint();
                }
            });
        }

        private int[] getMapBounds() {
            int pad = 24;
            int availW = getWidth() - pad * 2;
            int availH = getHeight() - pad * 2;
            double aspect = 1.42;
            int mapW = availW;
            int mapH = (int) (mapW / aspect);
            if (mapH > availH) {
                mapH = availH;
                mapW = (int) (mapH * aspect);
            }
            int ox = (getWidth() - mapW) / 2;
            int oy = (getHeight() - mapH) / 2;
            return new int[]{ox, oy, Math.max(100, mapW), Math.max(100, mapH)};
        }

        private void rebuildPolygonsIfNeeded() {
            if (getWidth() == lastW && getHeight() == lastH && !poligoaneJudete.isEmpty()) return;
            lastW = getWidth();
            lastH = getHeight();
            poligoaneJudete.clear();

            int[] b = getMapBounds();
            int ox = b[0], oy = b[1], mw = b[2], mh = b[3];

            double[][] romPts = {
                    {0.19, 0.12}, {0.35, 0.10}, {0.52, 0.11}, {0.63, 0.08}, {0.69, 0.18},
                    {0.76, 0.34}, {0.77, 0.52}, {0.88, 0.62}, {0.85, 0.72}, {0.81, 0.84},
                    {0.68, 0.81}, {0.55, 0.85}, {0.43, 0.84}, {0.31, 0.86}, {0.21, 0.79},
                    {0.15, 0.68}, {0.07, 0.56}, {0.11, 0.41}, {0.14, 0.25}
            };
            conturRomania = new Path2D.Double();
            for (int i = 0; i < romPts.length; i++) {
                double x = ox + romPts[i][0] * mw;
                double y = oy + romPts[i][1] * mh;
                if (i == 0) conturRomania.moveTo(x, y);
                else conturRomania.lineTo(x, y);
            }
            conturRomania.closePath();

            int n = toateJudetele.size();
            double[][] cx = new double[n][];
            for (int i = 0; i < n; i++) {
                RegiuneData r = toateJudetele.get(i);
                cx[i] = new double[]{ox + r.nx * mw, oy + r.ny * mh};
                poligoaneJudete.put(r.cod, new Path2D.Double());
            }

            int cols = 190, rows = 140;
            int[][] owner = new int[cols][rows];
            for (int[] row : owner) Arrays.fill(row, -1);

            double cellW = (double) mw / cols;
            double cellH = (double) mh / rows;

            for (int gx = 0; gx < cols; gx++) {
                for (int gy = 0; gy < rows; gy++) {
                    double px = ox + (gx + 0.5) * cellW;
                    double py = oy + (gy + 0.5) * cellH;
                    if (!conturRomania.contains(px, py)) continue;

                    int bestIdx = 0;
                    double bestDist = Double.MAX_VALUE;
                    for (int i = 0; i < n; i++) {
                        double dx = px - cx[i][0];
                        double dy = py - cx[i][1];
                        double d = (dx * dx + dy * dy) / (toateJudetele.get(i).radiusFactor);
                        if (d < bestDist) {
                            bestDist = d;
                            bestIdx = i;
                        }
                    }
                    owner[gx][gy] = bestIdx;
                    Path2D p = poligoaneJudete.get(toateJudetele.get(bestIdx).cod);
                    p.append(new Rectangle.Double(ox + gx * cellW, oy + gy * cellH, cellW + 0.5, cellH + 0.5), false);
                }
            }

            Path2D granite = new Path2D.Double();
            for (int gx = 0; gx < cols - 1; gx++) {
                for (int gy = 0; gy < rows - 1; gy++) {
                    int o = owner[gx][gy];
                    if (o == -1) continue;
                    int oRight = owner[gx + 1][gy];
                    int oDown = owner[gx][gy + 1];
                    if (oRight != -1 && oRight != o) {
                        double x = ox + (gx + 1) * cellW;
                        granite.moveTo(x, oy + gy * cellH);
                        granite.lineTo(x, oy + (gy + 1) * cellH);
                    }
                    if (oDown != -1 && oDown != o) {
                        double y = oy + (gy + 1) * cellH;
                        granite.moveTo(ox + gx * cellW, y);
                        granite.lineTo(ox + (gx + 1) * cellW, y);
                    }
                }
            }
            poligoaneJudete.put("_GRANITE", granite);
        }

        private Color getFillColorForRegiune(RegiuneData r, boolean isHov) {
            OrasPortofoliu inPort = gasesteInPortofoliu(r.cod);
            if (inPort == null) {
                if (darkMode) {
                    return isHov ? new Color(59, 130, 246) : new Color(51, 65, 85);
                } else {
                    return isHov ? new Color(147, 197, 253) : new Color(226, 232, 240);
                }
            } else {
                RezultatSimulare res = inPort.ultimulRezultat;
                double bugetEf = inPort.limitaActiva ? Math.min(inPort.bugetAlocat, inPort.plafonMaxim) : inPort.bugetAlocat;
                boolean pestePlafon = inPort.limitaActiva && (inPort.bugetAlocat > inPort.plafonMaxim || (res != null && res.totalCheltuieliAn > inPort.plafonMaxim));
                boolean ok = res != null && !pestePlafon && bugetEf >= res.totalCheltuieliAn && res.costMediuCititorLuna <= TINTA_LUNARA_PRIMAR;
                if (ok) {
                    return isHov ? new Color(34, 197, 94) : new Color(74, 222, 128);
                } else {
                    return isHov ? new Color(239, 68, 68) : new Color(248, 113, 113);
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            setBackground(bgMapSea());
            super.paintComponent(g);
            rebuildPolygonsIfNeeded();

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int[] b = getMapBounds();

            g2.setColor(darkMode ? new Color(0, 0, 0, 110) : new Color(148, 163, 184, 80));
            g2.translate(6, 6);
            g2.fill(conturRomania);
            g2.translate(-6, -6);

            for (RegiuneData r : toateJudetele) {
                Path2D poly = poligoaneJudete.get(r.cod);
                if (poly == null) continue;
                g2.setColor(getFillColorForRegiune(r, hoveredRegiune == r));
                g2.fill(poly);
            }

            Path2D granite = poligoaneJudete.get("_GRANITE");
            if (granite != null) {
                g2.setColor(darkMode ? new Color(100, 116, 139) : new Color(148, 163, 184));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(granite);
            }

            for (RegiuneData r : toateJudetele) {
                double px = b[0] + r.nx * b[2];
                double py = b[1] + r.ny * b[3];
                OrasPortofoliu inPort = gasesteInPortofoliu(r.cod);
                g2.setColor(darkMode ? new Color(241, 245, 249, 220) : new Color(30, 41, 59, 210));
                g2.fill(new Ellipse2D.Double(px - 2.3, py - 2.3, 4.6, 4.6));
                g2.setFont(new Font("SansSerif", Font.BOLD, 10));
                String tag = r.cod + ((inPort != null && inPort.limitaActiva) ? "🔒" : "");
                g2.drawString(tag, (int) px + 4, (int) py + 4);
            }

            g2.setColor(darkMode ? new Color(96, 165, 250) : new Color(30, 58, 138));
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(conturRomania);

            for (OrasPortofoliu o : portofoliu) {
                if (o.isCustom) {
                    double px = b[0] + o.nx * b[2];
                    double py = b[1] + o.ny * b[3];
                    boolean isHov = (hoveredCustom == o);
                    double rad = isHov ? 11 : 8;
                    g2.setColor(new Color(124, 58, 237));
                    g2.fill(new Ellipse2D.Double(px - rad, py - rad, rad * 2, rad * 2));
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2f));
                    g2.draw(new Ellipse2D.Double(px - rad, py - rad, rad * 2, rad * 2));
                    g2.setColor(textDark());
                    g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                    g2.drawString(o.nume + (o.limitaActiva ? " 🔒" : ""), (int) px + 11, (int) py + 4);
                }
            }

            // Card plutitor la hover
            if (hoveredCustom != null || hoveredRegiune != null) {
                String titlu, linie1, linie2, linie3;
                if (hoveredCustom != null) {
                    titlu = hoveredCustom.nume + " [Custom]";
                    linie1 = "Populație: " + nf.format(hoveredCustom.populatie) + " loc.";
                    linie2 = "Buget: " + nf.format(Math.round(hoveredCustom.bugetAlocat)) + " lei"
                            + (hoveredCustom.limitaActiva ? " (Plafon: " + nf.format(Math.round(hoveredCustom.plafonMaxim)) + ")" : "");
                    linie3 = hoveredCustom.ultimulRezultat != null
                            ? String.format("Cost: %.2f lei/cititor/lună — Click pt. editare", hoveredCustom.ultimulRezultat.costMediuCititorLuna)
                            : "Click pentru simulare";
                } else {
                    OrasPortofoliu inPort = gasesteInPortofoliu(hoveredRegiune.cod);
                    titlu = hoveredRegiune.nume + " [" + hoveredRegiune.cod + "]";
                    linie1 = "Populație: " + nf.format(hoveredRegiune.populatie) + " loc. | Potențial: " + hoveredRegiune.potentialPct + "%";
                    if (inPort != null && inPort.ultimulRezultat != null) {
                        linie2 = "Buget: " + nf.format(Math.round(inPort.bugetAlocat)) + " lei"
                                + (inPort.limitaActiva ? " (Plafon: " + nf.format(Math.round(inPort.plafonMaxim)) + ")" : "");
                        linie3 = String.format("Cost: %.2f lei/cititor/lună (%s cititori) — Click pt. editare",
                                inPort.ultimulRezultat.costMediuCititorLuna, nf.format(inPort.ultimulRezultat.cititoriMediiLunari));
                    } else {
                        linie2 = "Status: Neînrolat în portofoliu";
                        linie3 = "Click pentru a acorda buget și a rula optimizarea";
                    }
                }

                int cardW = 340, cardH = 88;
                int cardX = 18, cardY = 18;
                g2.setColor(new Color(15, 23, 42, 240));
                g2.fillRoundRect(cardX, cardY, cardW, cardH, 12, 12);
                g2.setColor(PRIMARY);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(cardX, cardY, cardW, cardH, 12, 12);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.drawString(titlu, cardX + 12, cardY + 22);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g2.setColor(new Color(203, 213, 225));
                g2.drawString(linie1, cardX + 12, cardY + 41);
                g2.drawString(linie2, cardX + 12, cardY + 58);
                g2.setColor(new Color(147, 197, 253));
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                g2.drawString(linie3, cardX + 12, cardY + 75);
            }

            g2.dispose();
        }
    }

    // =========================================================================
    // ECRAN 2: SIMULATORUL LOCAL (PENTRU JUDEȚUL / ORAȘUL SELECTAT)
    // =========================================================================
    private JPanel buildLocalScreen() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(bgApp());
        panel.setBorder(new EmptyBorder(6, 8, 8, 8));

        JPanel topPanel = createCardPanel(new BorderLayout(10, 4));
        topPanel.setBorder(new EmptyBorder(6, 10, 6, 10));

        JPanel leftTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        leftTop.setOpaque(false);

        JButton btnInapoi = createModernButton("← Salvează & Înapoi la Hartă", new Color(30, 41, 59), Color.WHITE);
        btnInapoi.addActionListener(e -> salveazaSiRevinoLaHarta());
        leftTop.add(btnInapoi);

        lblLocalTitlu = new JLabel("Județ / Oraș");
        lblLocalTitlu.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblLocalTitlu.setForeground(PRIMARY);
        leftTop.add(lblLocalTitlu);

        lblLocalBugetDisponibilNat = new JLabel("");
        lblLocalBugetDisponibilNat.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblLocalBugetDisponibilNat.setForeground(textMuted());
        leftTop.add(lblLocalBugetDisponibilNat);

        topPanel.add(leftTop, BorderLayout.NORTH);

        JPanel controlsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        controlsRow.setOpaque(false);

        controlsRow.add(new JLabel("Populație (P):"));
        spinPopulatie = new JSpinner(new SpinnerNumberModel(60_000, 1_000, 50_000_000, 5_000));
        spinPopulatie.setPreferredSize(new Dimension(105, 26));
        controlsRow.add(spinPopulatie);

        controlsRow.add(new JLabel("Potențial (%):"));
        spinPenetrarePct = new JSpinner(new SpinnerNumberModel(14, 3, 25, 1));
        spinPenetrarePct.setPreferredSize(new Dimension(48, 26));
        controlsRow.add(spinPenetrarePct);

        controlsRow.add(new JLabel("Buget Alocat (lei/an):"));
        spinBugetLocal = new JSpinner(new SpinnerNumberModel(900_000.0, 50_000.0, 50_000_000_000.0, 100_000.0));
        spinBugetLocal.setEditor(new JSpinner.NumberEditor(spinBugetLocal, "#,##0"));
        spinBugetLocal.setPreferredSize(new Dimension(135, 26));
        controlsRow.add(spinBugetLocal);

        // Buton & Spinner Limitare Buget (Plafon Maxim)
        btnLimitaBuget = new JToggleButton("🔓 Limită Buget (OFF)");
        btnLimitaBuget.setFocusPainted(false);
        btnLimitaBuget.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnLimitaBuget.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLimitaBuget.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        controlsRow.add(btnLimitaBuget);

        spinPlafonMaxLocal = new JSpinner(new SpinnerNumberModel(1_000_000.0, 50_000.0, 50_000_000_000.0, 100_000.0));
        spinPlafonMaxLocal.setEditor(new JSpinner.NumberEditor(spinPlafonMaxLocal, "#,##0"));
        spinPlafonMaxLocal.setPreferredSize(new Dimension(130, 26));
        spinPlafonMaxLocal.setEnabled(false);
        spinPlafonMaxLocal.setToolTipText("Plafonul maxim de buget permis pentru această localitate");
        controlsRow.add(spinPlafonMaxLocal);

        btnLimitaBuget.addActionListener(e -> {
            boolean on = btnLimitaBuget.isSelected();
            btnLimitaBuget.setText(on ? "🔒 Plafon Max (ON):" : "🔓 Limită Buget (OFF)");
            btnLimitaBuget.setForeground(on ? DANGER : textDark());
            spinPlafonMaxLocal.setEnabled(on);
            if (on) {
                double bugCur = ((Number) spinBugetLocal.getValue()).doubleValue();
                double plafCur = ((Number) spinPlafonMaxLocal.getValue()).doubleValue();
                if (plafCur < 50_000) {
                    spinPlafonMaxLocal.setValue(bugCur);
                } else if (bugCur > plafCur) {
                    spinBugetLocal.setValue(plafCur);
                }
                log("[PLAFON BUGET] Limita maximă activată la " + nf.format(((Number) spinPlafonMaxLocal.getValue()).doubleValue()) + " lei/an.");
            } else {
                log("[PLAFON BUGET] Limita maximă dezactivată.");
            }
            recalculeaza(false);
        });

        spinPlafonMaxLocal.addChangeListener(e -> {
            if (btnLimitaBuget.isSelected() && !isUpdating) {
                double plaf = ((Number) spinPlafonMaxLocal.getValue()).doubleValue();
                double bug = ((Number) spinBugetLocal.getValue()).doubleValue();
                if (bug > plaf) {
                    spinBugetLocal.setValue(plaf);
                }
                recalculeaza(false);
            }
        });

        chkCascada = new JCheckBox("Cascadă (ON)", true);
        chkCascada.setOpaque(false);
        chkCascada.setFont(chkCascada.getFont().deriveFont(Font.BOLD));
        controlsRow.add(chkCascada);

        JButton btnOptimizeaza = createModernButton("⚡ Optimizează Localitatea", PRIMARY, Color.WHITE);
        controlsRow.add(btnOptimizeaza);

        JButton btnScoate = createModernButton("Scoate", DANGER, Color.WHITE);
        btnScoate.addActionListener(e -> {
            if (orasActiv != null) {
                portofoliu.remove(orasActiv);
                orasActiv = null;
                actualizeazaStatisticiNationale();
                rootCards.show(rootContainer, "NATIONAL");
            }
        });
        controlsRow.add(btnScoate);

        topPanel.add(controlsRow, BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel leftContainer = new JPanel();
        leftContainer.setLayout(new BoxLayout(leftContainer, BoxLayout.Y_AXIS));
        leftContainer.setBackground(bgApp());
        leftContainer.setBorder(new EmptyBorder(2, 2, 4, 4));

        JPanel cartiPanel = createCardPanel(new GridLayout(1, 2, 6, 0));
        cartiPanel.setBorder(BorderFactory.createTitledBorder("Achiziție Cărți (Lacăt = ignoră optimizarea)"));
        cartiPanel.setMaximumSize(new Dimension(530, 175));

        JPanel fiziceWrapper = new JPanel(new BorderLayout(2, 4));
        fiziceWrapper.setOpaque(false);
        fiziceWrapper.setBorder(BorderFactory.createTitledBorder("Cărți Fizice"));
        JPanel fiziceHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        fiziceHeader.setOpaque(false);
        fiziceHeader.add(new JLabel("Blochează:"));
        btnLockFizice = createLockButton("Cărți Fizice");
        fiziceHeader.add(btnLockFizice);
        fiziceWrapper.add(fiziceHeader, BorderLayout.NORTH);

        JPanel fiziceGrid = new JPanel(new GridLayout(3, 2, 4, 5));
        fiziceGrid.setOpaque(false);
        spinFizic10 = createBookSpinner(1200);
        spinFizic50 = createBookSpinner(1600);
        spinFizic80 = createBookSpinner(500);
        fiziceGrid.add(new JLabel("10 lei:")); fiziceGrid.add(spinFizic10);
        fiziceGrid.add(new JLabel("50 lei:")); fiziceGrid.add(spinFizic50);
        fiziceGrid.add(new JLabel("80 lei:")); fiziceGrid.add(spinFizic80);
        fiziceWrapper.add(fiziceGrid, BorderLayout.CENTER);

        JPanel audioWrapper = new JPanel(new BorderLayout(2, 4));
        audioWrapper.setOpaque(false);
        audioWrapper.setBorder(BorderFactory.createTitledBorder("Cărți Audio"));
        JPanel audioHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        audioHeader.setOpaque(false);
        audioHeader.add(new JLabel("Blochează:"));
        btnLockAudio = createLockButton("Cărți Audio");
        audioHeader.add(btnLockAudio);
        audioWrapper.add(audioHeader, BorderLayout.NORTH);

        JPanel audioGrid = new JPanel(new GridLayout(3, 2, 4, 5));
        audioGrid.setOpaque(false);
        spinAudio5 = createBookSpinner(900);
        spinAudio15 = createBookSpinner(700);
        spinAudio30 = createBookSpinner(350);
        audioGrid.add(new JLabel("5 lei:"));  audioGrid.add(spinAudio5);
        audioGrid.add(new JLabel("15 lei:")); audioGrid.add(spinAudio15);
        audioGrid.add(new JLabel("30 lei:")); audioGrid.add(spinAudio30);
        audioWrapper.add(audioGrid, BorderLayout.CENTER);

        cartiPanel.add(fiziceWrapper);
        cartiPanel.add(audioWrapper);
        leftContainer.add(cartiPanel);

        JPanel salariiOuter = createCardPanel(new BorderLayout(4, 4));
        salariiOuter.setBorder(BorderFactory.createTitledBorder("Salarii Angajați (lei / lună)"));
        salariiOuter.setMaximumSize(new Dimension(530, 115));

        JPanel salariiHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        salariiHeader.setOpaque(false);
        salariiHeader.add(new JLabel("Blochează salarii:"));
        btnLockSalarii = createLockButton("Salarii Angajați");
        salariiHeader.add(btnLockSalarii);
        salariiOuter.add(salariiHeader, BorderLayout.NORTH);

        JPanel salariiPanel = new JPanel(new GridLayout(2, 2, 8, 5));
        salariiPanel.setOpaque(false);
        salariiPanel.setBorder(new EmptyBorder(0, 4, 2, 4));
        spinSalBibliotecar = new JSpinner(new SpinnerNumberModel(4200, 3300, 50000, 100));
        spinSalBibliotecar.setPreferredSize(new Dimension(110, 24));
        spinSalSupraveghetor = new JSpinner(new SpinnerNumberModel(5800, 4000, 60000, 100));
        spinSalSupraveghetor.setPreferredSize(new Dimension(110, 24));

        salariiPanel.add(new JLabel("Salariu Bibliotecar:"));   salariiPanel.add(spinSalBibliotecar);
        salariiPanel.add(new JLabel("Salariu Supraveghetor:")); salariiPanel.add(spinSalSupraveghetor);
        salariiOuter.add(salariiPanel, BorderLayout.CENTER);

        leftContainer.add(Box.createVerticalStrut(6));
        leftContainer.add(salariiOuter);

        JPanel opPanel = createCardPanel(null);
        opPanel.setLayout(new BoxLayout(opPanel, BoxLayout.Y_AXIS));
        opPanel.setBorder(BorderFactory.createTitledBorder("Spațiu, Utilități, Personal & Google Ads"));
        opPanel.setMaximumSize(new Dimension(530, 365));

        sldSuprafata = new JSlider(60, 500000, 180);
        lblSuprafataVal = new JLabel();
        btnLockSuprafata = createLockButton("Suprafață");
        opPanel.add(createSliderPanel("Suprafață (m²):", sldSuprafata, lblSuprafataVal, btnLockSuprafata));

        sldUtilitatiPct = new JSlider(40, 130, 100);
        lblUtilitatiPctVal = new JLabel();
        btnLockUtilitati = createLockButton("Utilități");
        opPanel.add(createSliderPanel("Utilități (căldură/lumină):", sldUtilitatiPct, lblUtilitatiPctVal, btnLockUtilitati));

        sldBibliotecari = new JSlider(1, 5000, 3);
        lblBibliotecariVal = new JLabel();
        btnLockBibliotecari = createLockButton("Bibliotecari");
        opPanel.add(createSliderPanel("Nr. bibliotecari:", sldBibliotecari, lblBibliotecariVal, btnLockBibliotecari));

        sldGoogleAds = new JSlider(0, 25000000, 30000);
        lblGoogleAdsVal = new JLabel();
        btnLockGoogleAds = createLockButton("Buget Google Ads");
        opPanel.add(createSliderPanel("Buget Google Ads:", sldGoogleAds, lblGoogleAdsVal, btnLockGoogleAds));

        JPanel adsStatsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        adsStatsRow.setOpaque(false);
        lblGoogleAdsStats = new JLabel("Ads: —");
        lblGoogleAdsStats.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblGoogleAdsStats.setForeground(PRIMARY);
        adsStatsRow.add(lblGoogleAdsStats);
        opPanel.add(adsStatsRow);

        leftContainer.add(Box.createVerticalStrut(6));
        leftContainer.add(opPanel);

        JScrollPane leftScroll = new JScrollPane(leftContainer,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        leftScroll.setPreferredSize(new Dimension(555, 0));
        leftScroll.setBorder(null);
        panel.add(leftScroll, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout(6, 6));
        rightPanel.setOpaque(false);

        JPanel eqPanel = createCardPanel(new GridLayout(3, 1, 2, 2));
        eqPanel.setBorder(BorderFactory.createTitledBorder("Ecuația Cheltuielilor & Eficiență (Țintă: ≤ 10 lei/cititor/lună)"));

        lblEcuatieLive = new JLabel("", SwingConstants.CENTER);
        lblEcuatieLive.setFont(new Font("Monospaced", Font.BOLD, 11));
        eqPanel.add(lblEcuatieLive);

        lblRezultatPrincipal = new JLabel("", SwingConstants.CENTER);
        lblRezultatPrincipal.setFont(new Font("SansSerif", Font.BOLD, 14));
        eqPanel.add(lblRezultatPrincipal);

        lblStatusTinta = new JLabel("", SwingConstants.CENTER);
        lblStatusTinta.setFont(new Font("SansSerif", Font.BOLD, 13));
        eqPanel.add(lblStatusTinta);

        rightPanel.add(eqPanel, BorderLayout.NORTH);

        JPanel centerRight = new JPanel(new BorderLayout(6, 6));
        centerRight.setOpaque(false);

        graficCostCititor = new GraficAnualPanel(0);
        graficCheltuieli = new GraficAnualPanel(1);
        graficUtilitati = new GraficAnualPanel(2);
        graficCititori = new GraficAnualPanel(3);
        graficTrepte = new GraficTreptePanel();
        graficSaturatie = new GraficSaturatiePanel();

        JTabbedPane tabsGrafice = new JTabbedPane();
        tabsGrafice.setFont(new Font("SansSerif", Font.BOLD, 11));
        tabsGrafice.setPreferredSize(new Dimension(0, 380));

        tabsGrafice.addTab("1. Cost / Cititor", wrapGraph("Evoluție Lunară Cost / Cititor (Prag: 10 lei/lună)", graficCostCititor));
        tabsGrafice.addTab("2. Cheltuieli", wrapGraph("Cheltuieli Lunare Totale (CAPEX Trim. I + OPEX)", graficCheltuieli));
        tabsGrafice.addTab("3. Utilități", wrapGraph("Costuri Utilități: Căldură (Sinus) vs. Lumină & Apă", graficUtilitati));
        tabsGrafice.addTab("4. Cititori & Ads", wrapGraph("Cititori Activi Lunari & Aport Google Ads", graficCititori));
        tabsGrafice.addTab("5. Trepte Filiale", wrapGraph("Funcție în Trepte: Nr. Filiale vs. Stoc Cărți Fizice", graficTrepte));
        tabsGrafice.addTab("6. Saturație", wrapGraph("Curba cu Randament Descrescător (1 - e^-x/k)", graficSaturatie));

        centerRight.add(tabsGrafice, BorderLayout.CENTER);

        JPanel splitBottom = new JPanel(new GridLayout(1, 2, 6, 0));
        splitBottom.setOpaque(false);
        splitBottom.setPreferredSize(new Dimension(0, 155));

        tableModelLocal = new DefaultTableModel(new String[]{"Categorie (Anual)", "Sumă (lei)", "Detalii"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModelLocal);
        table.setRowHeight(19);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Structura Cheltuielilor Anuale"));
        splitBottom.add(tableScroll);

        JPanel healthPanel = createCardPanel(new GridLayout(4, 2, 6, 4));
        healthPanel.setBorder(BorderFactory.createTitledBorder("Sănătatea Bibliotecii"));

        barSpatiu = createBar();
        barUtilitati = createBar();
        barPersonal = createBar();
        barBuget = createBar();

        healthPanel.add(new JLabel("Capacitate Spațiu:")); healthPanel.add(barSpatiu);
        healthPanel.add(new JLabel("Confort Utilități:"));  healthPanel.add(barUtilitati);
        healthPanel.add(new JLabel("Acoperire Personal:")); healthPanel.add(barPersonal);
        healthPanel.add(new JLabel("Grad Utilizare Buget:")); healthPanel.add(barBuget);

        splitBottom.add(healthPanel);
        centerRight.add(splitBottom, BorderLayout.SOUTH);

        rightPanel.add(centerRight, BorderLayout.CENTER);

        JPanel logPanel = createCardPanel(new BorderLayout(4, 2));
        logPanel.setBorder(BorderFactory.createTitledBorder("Log Activitate & Diagnostic"));

        txtLog = new JTextArea(3, 40);
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logPanel.add(new JScrollPane(txtLog), BorderLayout.CENTER);

        JButton btnClearLog = new JButton("Curăță Log");
        btnClearLog.addActionListener(e -> txtLog.setText(""));
        JPanel logBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        logBottom.setOpaque(false);
        logBottom.add(btnClearLog);
        logPanel.add(logBottom, BorderLayout.SOUTH);

        rightPanel.add(logPanel, BorderLayout.SOUTH);
        panel.add(rightPanel, BorderLayout.CENTER);

        spinPopulatie.addChangeListener(e -> recalculeaza(true));
        spinPenetrarePct.addChangeListener(e -> recalculeaza(true));
        spinBugetLocal.addChangeListener(e -> {
            if (!isUpdating && btnLimitaBuget.isSelected()) {
                double plaf = ((Number) spinPlafonMaxLocal.getValue()).doubleValue();
                double val = ((Number) spinBugetLocal.getValue()).doubleValue();
                if (val > plaf) {
                    isUpdating = true;
                    spinBugetLocal.setValue(plaf);
                    isUpdating = false;
                    log("[PLAFON BUGET] Bugetul alocat a fost limitat la plafonul maxim de " + nf.format(plaf) + " lei/an.");
                }
            }
            recalculeaza(false);
        });
        chkCascada.addActionListener(e -> recalculeaza(true));

        spinFizic10.addChangeListener(e -> recalculeaza(true));
        spinFizic50.addChangeListener(e -> recalculeaza(true));
        spinFizic80.addChangeListener(e -> recalculeaza(true));
        spinAudio5.addChangeListener(e -> recalculeaza(true));
        spinAudio15.addChangeListener(e -> recalculeaza(true));
        spinAudio30.addChangeListener(e -> recalculeaza(true));

        spinSalBibliotecar.addChangeListener(e -> recalculeaza(false));
        spinSalSupraveghetor.addChangeListener(e -> recalculeaza(false));

        sldSuprafata.addChangeListener(e -> recalculeaza(false));
        sldUtilitatiPct.addChangeListener(e -> recalculeaza(false));
        sldBibliotecari.addChangeListener(e -> recalculeaza(false));
        sldGoogleAds.addChangeListener(e -> recalculeaza(true));

        btnOptimizeaza.addActionListener(e -> optimizeazaBugetLocal());

        return panel;
    }

    private void deschideSimulatorLocal(OrasPortofoliu oras) {
        this.orasActiv = oras;
        isUpdating = true;

        lblLocalTitlu.setText(oras.nume + (oras.isCustom ? " [Custom]" : " [Județ]"));
        double alocatAlti = getBugetTotalAlocat() - oras.bugetAlocat;
        double maxDisponibil = Math.max(oras.bugetAlocat, getBugetNationalTotal() - alocatAlti);
        lblLocalBugetDisponibilNat.setText("(Disponibil național: " + nf.format(Math.round(maxDisponibil)) + " lei/an)");

        spinPopulatie.setValue(oras.populatie);
        spinPenetrarePct.setValue(oras.potentialPct);
        spinBugetLocal.setValue(oras.bugetAlocat);

        btnLimitaBuget.setSelected(oras.limitaActiva);
        btnLimitaBuget.setText(oras.limitaActiva ? "🔒 Plafon Max (ON):" : "🔓 Limită Buget (OFF)");
        btnLimitaBuget.setForeground(oras.limitaActiva ? DANGER : textDark());
        spinPlafonMaxLocal.setEnabled(oras.limitaActiva);
        spinPlafonMaxLocal.setValue(Math.max(50_000.0, oras.plafonMaxim));

        spinFizic10.setValue(oras.f10);
        spinFizic50.setValue(oras.f50);
        spinFizic80.setValue(oras.f80);
        spinAudio5.setValue(oras.a5);
        spinAudio15.setValue(oras.a15);
        spinAudio30.setValue(oras.a30);

        spinSalBibliotecar.setValue(oras.salBibl);
        spinSalSupraveghetor.setValue(oras.salSupr);

        sldSuprafata.setValue(Math.min(sldSuprafata.getMaximum(), Math.max(sldSuprafata.getMinimum(), oras.suprafata)));
        sldUtilitatiPct.setValue(oras.utilitatiPct);
        sldBibliotecari.setValue(Math.min(sldBibliotecari.getMaximum(), Math.max(sldBibliotecari.getMinimum(), oras.bibliotecari)));
        sldGoogleAds.setValue(Math.min(sldGoogleAds.getMaximum(), Math.max(sldGoogleAds.getMinimum(), oras.bugetAds)));

        btnLockFizice.setSelected(false);
        btnLockAudio.setSelected(false);
        btnLockSalarii.setSelected(false);
        btnLockSuprafata.setSelected(false);
        btnLockUtilitati.setSelected(false);
        btnLockBibliotecari.setSelected(false);
        btnLockGoogleAds.setSelected(false);

        isUpdating = false;
        txtLog.setText("");
        log("Deschis simulatorul pentru: " + oras.nume + " (Populație: " + nf.format(oras.populatie) + ").");
        recalculeaza(false);
        rootCards.show(rootContainer, "LOCAL");
    }

    private void salveazaSiRevinoLaHarta() {
        if (orasActiv != null) {
            double bugetNou = ((Number) spinBugetLocal.getValue()).doubleValue();
            boolean limActiva = btnLimitaBuget.isSelected();
            double plafMax = ((Number) spinPlafonMaxLocal.getValue()).doubleValue();
            if (limActiva && bugetNou > plafMax) {
                bugetNou = plafMax;
            }

            double alocatAlti = getBugetTotalAlocat() - orasActiv.bugetAlocat;
            if (alocatAlti + bugetNou > getBugetNationalTotal()) {
                JOptionPane.showMessageDialog(this,
                        "Bugetul alocat acestei localități depășește Bugetul Național Total rămas (" +
                        nf.format(Math.round(getBugetNationalTotal() - alocatAlti)) + " lei)!",
                        "Depășire Buget Național", JOptionPane.WARNING_MESSAGE);
                return;
            }

            orasActiv.populatie = ((Number) spinPopulatie.getValue()).intValue();
            orasActiv.potentialPct = ((Number) spinPenetrarePct.getValue()).intValue();
            orasActiv.bugetAlocat = bugetNou;
            orasActiv.limitaActiva = limActiva;
            orasActiv.plafonMaxim = plafMax;

            orasActiv.f10 = ((Number) spinFizic10.getValue()).intValue();
            orasActiv.f50 = ((Number) spinFizic50.getValue()).intValue();
            orasActiv.f80 = ((Number) spinFizic80.getValue()).intValue();
            orasActiv.a5 = ((Number) spinAudio5.getValue()).intValue();
            orasActiv.a15 = ((Number) spinAudio15.getValue()).intValue();
            orasActiv.a30 = ((Number) spinAudio30.getValue()).intValue();

            orasActiv.salBibl = ((Number) spinSalBibliotecar.getValue()).intValue();
            orasActiv.salSupr = ((Number) spinSalSupraveghetor.getValue()).intValue();
            orasActiv.suprafata = sldSuprafata.getValue();
            orasActiv.utilitatiPct = sldUtilitatiPct.getValue();
            orasActiv.bibliotecari = sldBibliotecari.getValue();
            orasActiv.bugetAds = sldGoogleAds.getValue();

            orasActiv.ultimulRezultat = simuleazaPentruParametri(
                    orasActiv.populatie, orasActiv.potentialPct,
                    orasActiv.f10, orasActiv.f50, orasActiv.f80,
                    orasActiv.a5, orasActiv.a15, orasActiv.a30,
                    orasActiv.suprafata, orasActiv.utilitatiPct, orasActiv.bibliotecari,
                    orasActiv.salBibl, orasActiv.salSupr, orasActiv.bugetAds
            );
            orasActiv = null;
        }
        actualizeazaStatisticiNationale();
        rootCards.show(rootContainer, "NATIONAL");
    }

    // --- HELPERS UI MODERN (FlatLaf) ---

    private JPanel createCardPanel(LayoutManager layout) {
        JPanel p = (layout != null) ? new JPanel(layout) : new JPanel();
        p.setBackground(bgCard());
        p.putClientProperty(FlatClientProperties.STYLE, "arc: 14");
        p.setBorder(new LineBorder(borderSubtle(), 1, true));
        return p;
    }

    private JButton createModernButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; margin: 6,12,6,12; borderWidth: 0");
        return btn;
    }

    private JPanel wrapGraph(String title, JPanel graph) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(bgCard());
        cell.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(borderSubtle(), 1, true),
                new EmptyBorder(4, 6, 4, 6)
        ));
        JLabel lbl = new JLabel(title, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(textDark());
        cell.add(lbl, BorderLayout.NORTH);
        cell.add(graph, BorderLayout.CENTER);
        return cell;
    }

    private JToggleButton createLockButton(String numeVariabila) {
        JToggleButton btn = new JToggleButton(new LockIcon(false));
        btn.setSelectedIcon(new LockIcon(true));
        btn.setPreferredSize(new Dimension(24, 20));
        btn.setFocusPainted(false);
        btn.setToolTipText("Lacăt DESCHIS: " + numeVariabila + " se ajustează automat.");
        btn.addActionListener(e -> {
            boolean locked = btn.isSelected();
            btn.setToolTipText(locked
                    ? "Lacăt ÎNCHIS: " + numeVariabila + " rămâne fix la cascadă și optimizare."
                    : "Lacăt DESCHIS: " + numeVariabila + " se ajustează automat.");
            log("[LACĂT] " + numeVariabila + ": " + (locked ? "BLOCAT" : "DEBLOCAT"));
            if (!locked) {
                recalculeaza(true);
            }
        });
        return btn;
    }

    private void log(String mesaj) {
        String ora = LocalTime.now().format(timeFmt);
        txtLog.append("[" + ora + "] " + mesaj + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }

    private JSpinner createBookSpinner(int initialVal) {
        JSpinner sp = new JSpinner(new SpinnerNumberModel(initialVal, 0, 2_000_000, 100));
        sp.setPreferredSize(new Dimension(78, 22));
        sp.setMinimumSize(new Dimension(70, 22));
        return sp;
    }

    private JPanel createSliderPanel(String title, JSlider slider, JLabel valLabel, JToggleButton lockBtn) {
        JPanel p = new JPanel(new BorderLayout(2, 1));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(2, 6, 2, 6));
        slider.setOpaque(false);
        slider.setPreferredSize(new Dimension(490, 22));
        slider.setMinimumSize(new Dimension(400, 22));

        JPanel top = new JPanel(new BorderLayout(4, 0));
        top.setOpaque(false);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        top.add(lblTitle, BorderLayout.WEST);

        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        rightTop.setOpaque(false);
        valLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        rightTop.add(valLabel);
        if (lockBtn != null) {
            rightTop.add(lockBtn);
        }
        top.add(rightTop, BorderLayout.EAST);

        p.add(top, BorderLayout.NORTH);
        p.add(slider, BorderLayout.CENTER);
        return p;
    }

    private JProgressBar createBar() {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        return bar;
    }

    // =========================================================================
    // MOTOR MATEMATIC & OPTIMIZARE (CU SCENARII ECONOMICE & PLAFOANE)
    // =========================================================================

    private double getCapacitateFiliala(int populatie) {
        return Math.min(15000.0, Math.max(2000.0, 1400.0 * Math.log10(Math.max(10, populatie))));
    }

    private double getChiriePerMpLuna(int populatie) {
        return 10.0 + 7.5 * Math.log(Math.max(2.0, populatie / 1000.0));
    }

    private int calculeazaFilialeCarti(long totalFizice, int populatie) {
        return Math.max(1, (int) Math.ceil(totalFizice / getCapacitateFiliala(populatie)));
    }

    private int calculeazaFilialePopulatie(int populatie) {
        return Math.max(1, (int) Math.ceil(populatie / 35000.0));
    }

    private int calculeazaSuprafataNecesara(long totalFizice, int nrFiliale) {
        int dinCarti = (int) Math.ceil(totalFizice / 20.0);
        int dinFiliale = nrFiliale * 75;
        return Math.max(75, Math.max(dinCarti, dinFiliale));
    }

    private int calculeazaBibliotecariNecesari(long totalFizice, int nrFiliale, int cititoriMedii) {
        int dinCarti = (int) Math.ceil(totalFizice / 1800.0);
        int dinCititori = (int) Math.ceil(cititoriMedii / 1300.0);
        return Math.max(1, Math.max(nrFiliale, Math.max(dinCarti, dinCititori)));
    }

    private double getSezonalitateCititori(int lunaIndex) {
        int m = lunaIndex + 1;
        return 1.0 - 0.18 * Math.cos((4.0 * Math.PI * (m - 1)) / 12.0)
                   + 0.08 * Math.cos((2.0 * Math.PI * (m - 10)) / 12.0);
    }

    private double getFactorTermic(int lunaIndex) {
        int m = lunaIndex + 1;
        double multScenariu = (scenariuIndex == 1) ? 1.35 : 1.0; // Iarnă severă +35%
        return (0.95 + 0.65 * Math.cos((2.0 * Math.PI * (m - 1)) / 12.0)
                     + 0.25 * Math.cos((4.0 * Math.PI * (m - 1)) / 12.0)) * multScenariu;
    }

    private double getFactorIluminat(int lunaIndex) {
        int m = lunaIndex + 1;
        return 1.0 + 0.30 * Math.cos((2.0 * Math.PI * (m - 1)) / 12.0);
    }

    private RezultatSimulare simuleazaPentruParametri(int populatie, int potentialPct,
                                                       int f10, int f50, int f80,
                                                       int a5, int a15, int a30,
                                                       int suprafata, int utilitatiPct, int bibliotecari,
                                                       double salBibl, double salSupr,
                                                       double bugetGoogleAdsAn) {
        RezultatSimulare rez = new RezultatSimulare();

        double multPotential = (scenariuIndex == 3) ? 1.25 : 1.0; // Anul Lecturii +25%
        double penetrareMax = Math.min(0.45, (potentialPct / 100.0) * multPotential);
        double plafonCititoriOras = Math.max(100.0, (double) populatie * penetrareMax);

        long totalFizice = (long) f10 + f50 + f80;
        long totalAudio = (long) a5 + a15 + a30;

        rez.populatie = populatie;
        rez.plafonCititoriOras = plafonCititoriOras;
        rez.totalFizice = totalFizice;
        rez.capFiliala = getCapacitateFiliala(populatie);
        rez.nrFilialeCarti = calculeazaFilialeCarti(totalFizice, populatie);
        rez.nrFilialePop = calculeazaFilialePopulatie(populatie);
        rez.nrFiliale = Math.max(rez.nrFilialeCarti, rez.nrFilialePop);
        rez.suprafataNec = calculeazaSuprafataNecesara(totalFizice, rez.nrFiliale);

        double kFizic = Math.max(1000.0, 0.045 * populatie);
        double kAudio = Math.max(500.0, 0.025 * populatie);

        double scorFizic = f10 * 0.75 + f50 * 1.50 + f80 * 2.25;
        double scorAudio = a5 * 0.50 + a15 * 1.05 + a30 * 1.70;

        rez.scorTotalCarti = scorFizic + scorAudio;
        rez.kSaturatieTotal = kFizic + kAudio;

        double pctFizic = 1.0 - Math.exp(-scorFizic / kFizic);
        double pctAudio = 1.0 - Math.exp(-scorAudio / kAudio);
        double calitateOferta = Math.min(1.0, 0.75 * pctFizic + 0.25 * pctAudio);

        double cititoriOrganiciBaza = plafonCititoriOras * (0.02 + 0.56 * pctFizic + 0.18 * pctAudio);

        rez.bibliotecariNec = calculeazaBibliotecariNecesari(totalFizice, rez.nrFiliale, (int) Math.round(cititoriOrganiciBaza * 1.25));
        rez.supraveghetori = bibliotecari / 5;

        rez.scorSpatiu = Math.min(100, (int) Math.round((double) suprafata / rez.suprafataNec * 100.0));
        rez.scorPersonal = Math.min(100, (int) Math.round((double) bibliotecari / rez.bibliotecariNec * 100.0));
        rez.scorUtilitati = Math.min(100, utilitatiPct);

        double multMotivareSalariu = Math.min(1.12, Math.max(0.86, 0.88 + 0.12 * (salBibl / 4200.0)));

        double multSanatate = (0.45 + 0.55 * (rez.scorSpatiu / 100.0))
                            * (0.30 + 0.70 * (rez.scorUtilitati / 100.0))
                            * (0.50 + 0.50 * (rez.scorPersonal / 100.0))
                            * multMotivareSalariu;

        double costCartiAn = (f10 * 10.0 + f50 * 50.0 + f80 * 80.0) + (a5 * 5.0 + a15 * 15.0 + a30 * 30.0);
        double costMobilierAn = Math.ceil(totalFizice / 500.0) * 3500.0;
        double capexTotal = costCartiAn + costMobilierAn;

        double multSalariiScenariu = (scenariuIndex == 2) ? 1.15 : 1.0; // Creștere salariu minim +15%
        double costSalariiLuna = (bibliotecari * salBibl + rez.supraveghetori * salSupr) * multSalariiScenariu;
        double costChirieLuna = suprafata * getChiriePerMpLuna(populatie);
        double costITLuna = 1500.0 + 1200.0 * Math.ceil((totalFizice + totalAudio) / 2500.0);

        double clickuriAcumulate = 0.0;
        double sumaConversii = 0.0;
        long sumaCititoriAn = 0;

        for (int m = 0; m < 12; m++) {
            double sezCit = getSezonalitateCititori(m);

            double audientaMaxLuna = Math.max(200.0, 0.14 * populatie * sezCit);
            double bugetAdsLuna = bugetGoogleAdsAn / 12.0;

            double clicks = 0.0;
            double costAdsReal = 0.0;
            double cpc = 0.70;
            if (bugetAdsLuna > 0) {
                double a = 1.80 / audientaMaxLuna;
                double b = 0.70;
                double disc = b * b + 4.0 * a * bugetAdsLuna;
                double clicksTeoretic = (-b + Math.sqrt(disc)) / (2.0 * a);
                clicks = Math.min(audientaMaxLuna, clicksTeoretic);
                cpc = 0.70 + 1.80 * (clicks / audientaMaxLuna);
                costAdsReal = clicks * cpc;
            }

            double multRetargeting = 1.0 + 0.45 * (1.0 - Math.exp(-clickuriAcumulate / Math.max(400.0, 0.12 * populatie)));
            double rataConversie = (0.06 + 0.28 * calitateOferta) * multSanatate * multRetargeting;

            double cititoriAds = clicks * rataConversie;
            double cititoriOrg = cititoriOrganiciBaza * multSanatate * sezCit;

            int cititoriLuna = (int) Math.max(15, Math.round(Math.min(plafonCititoriOras, cititoriOrg + cititoriAds)));

            clickuriAcumulate += clicks;
            sumaConversii += rataConversie;

            double uPct = utilitatiPct / 100.0;
            double termicLuna = suprafata * 9.5 * uPct * getFactorTermic(m);
            double electricLuna = (suprafata * 5.5 * getFactorIluminat(m) + 0.25 * cititoriLuna) * uPct;

            double capexLuna = (m < 3) ? (capexTotal / 3.0) : 0.0;
            double totalLuna = capexLuna + costSalariiLuna + costChirieLuna + termicLuna + electricLuna + costITLuna + costAdsReal;

            rez.clickuriAds[m] = (int) Math.round(clicks);
            rez.cpcLunar[m] = cpc;
            rez.conversieLunaraPct[m] = rataConversie * 100.0;
            rez.costAdsReal[m] = costAdsReal;
            rez.cititoriActivi[m] = cititoriLuna;
            rez.cititoriOrganici[m] = (int) Math.round(cititoriOrg);
            rez.cititoriDinAds[m] = (int) Math.round(cititoriAds);
            rez.costTermic[m] = termicLuna;
            rez.costElectric[m] = electricLuna;
            rez.cheltuieliTotale[m] = totalLuna;
            rez.costPerCititor[m] = totalLuna / Math.max(1, cititoriLuna);

            rez.totalCheltuieliAn += totalLuna;
            rez.totalAdsCheltuitAn += costAdsReal;
            rez.totalClickuriAn += rez.clickuriAds[m];
            sumaCititoriAn += cititoriLuna;
        }

        rez.cititoriMediiLunari = (int) Math.round(sumaCititoriAn / 12.0);
        rez.cpcMediu = (rez.totalClickuriAn > 0) ? (rez.totalAdsCheltuitAn / rez.totalClickuriAn) : 0.70;
        rez.conversieMediePct = (sumaConversii / 12.0) * 100.0;
        rez.costMediuCititorLuna = (rez.totalCheltuieliAn / Math.max(1, rez.cititoriMediiLunari)) / 12.0;

        return rez;
    }

    private void ruleazaOptimizarePeObiect(OrasPortofoliu o) {
        int populatie = o.populatie;
        int potentialPct = o.potentialPct;
        double bugetEfectiv = o.limitaActiva ? Math.min(o.bugetAlocat, o.plafonMaxim) : o.bugetAlocat;
        if (o.limitaActiva && o.bugetAlocat > o.plafonMaxim) {
            o.bugetAlocat = o.plafonMaxim;
        }

        double factorPop = Math.max(0.2, populatie / 50000.0);
        int stepFiz = Math.max(100, (int) Math.round(250 * factorPop));
        int stepAud = Math.max(50, (int) Math.round(150 * factorPop));

        double bestCost = Double.MAX_VALUE;
        boolean found = false;

        int baseAds = Math.max(3000, (int) Math.round(12000 * factorPop));
        int[] adsOptions = {0, baseAds / 2, baseAds, baseAds * 2, baseAds * 4, baseAds * 7};
        double[][] salCandidates = {
                {3700.0, 4800.0},
                {4200.0, 5600.0},
                {4800.0, 6400.0}
        };

        for (double[] salPair : salCandidates) {
            double sBibl = salPair[0];
            double sSupr = salPair[1];

            for (int p = 2; p <= 12; p++) {
                int f10 = Math.min(2_000_000, p * stepFiz);
                int f50 = Math.min(2_000_000, (int) (p * stepFiz * 1.1));
                int f80 = Math.min(2_000_000, (int) (p * stepFiz * 0.25));
                long totF = (long) f10 + f50 + f80;

                int nrFil = Math.max(calculeazaFilialeCarti(totF, populatie), calculeazaFilialePopulatie(populatie));
                int sup = calculeazaSuprafataNecesara(totF, nrFil);
                int bibl = calculeazaBibliotecariNecesari(totF, nrFil, (int) (populatie * 0.08));

                for (int a = 0; a <= 8; a++) {
                    int a5 = Math.min(2_000_000, a * stepAud);
                    int a15 = Math.min(2_000_000, a * stepAud);
                    int a30 = Math.min(2_000_000, (int) (a * stepAud * 0.4));

                    for (int ads : adsOptions) {
                        RezultatSimulare r = simuleazaPentruParametri(populatie, potentialPct, f10, f50, f80, a5, a15, a30, sup, 100, bibl, sBibl, sSupr, ads);
                        if (r.scorSpatiu >= 95 && r.scorPersonal >= 95 && r.totalCheltuieliAn <= bugetEfectiv && r.costMediuCititorLuna < bestCost) {
                            found = true;
                            bestCost = r.costMediuCititorLuna;
                            o.f10 = f10; o.f50 = f50; o.f80 = f80;
                            o.a5 = a5; o.a15 = a15; o.a30 = a30;
                            o.salBibl = (int) sBibl; o.salSupr = (int) sSupr;
                            o.suprafata = sup; o.utilitatiPct = 100; o.bibliotecari = bibl;
                            o.bugetAds = ads;
                            o.ultimulRezultat = r;
                        }
                    }
                }
            }
        }

        if (!found) {
            o.ultimulRezultat = simuleazaPentruParametri(o.populatie, o.potentialPct, o.f10, o.f50, o.f80,
                    o.a5, o.a15, o.a30, o.suprafata, o.utilitatiPct, o.bibliotecari, o.salBibl, o.salSupr, o.bugetAds);
        }
    }

    private void recalculeaza(boolean triggeredByCascada) {
        if (isUpdating) return;
        isUpdating = true;

        int populatie = ((Number) spinPopulatie.getValue()).intValue();
        int potentialPct = ((Number) spinPenetrarePct.getValue()).intValue();
        int f10 = ((Number) spinFizic10.getValue()).intValue();
        int f50 = ((Number) spinFizic50.getValue()).intValue();
        int f80 = ((Number) spinFizic80.getValue()).intValue();
        long totalFizice = (long) f10 + f50 + f80;

        int a5 = ((Number) spinAudio5.getValue()).intValue();
        int a15 = ((Number) spinAudio15.getValue()).intValue();
        int a30 = ((Number) spinAudio30.getValue()).intValue();
        long totalAudio = (long) a5 + a15 + a30;

        double salBibl = ((Number) spinSalBibliotecar.getValue()).doubleValue();
        double salSupr = ((Number) spinSalSupraveghetor.getValue()).doubleValue();
        double bugetAds = sldGoogleAds.getValue();

        if (chkCascada.isSelected() && triggeredByCascada) {
            RezultatSimulare pre = simuleazaPentruParametri(populatie, potentialPct, f10, f50, f80, a5, a15, a30,
                    sldSuprafata.getValue(), sldUtilitatiPct.getValue(), sldBibliotecari.getValue(),
                    salBibl, salSupr, bugetAds);

            if (!btnLockSuprafata.isSelected()) {
                int newSup = Math.min(sldSuprafata.getMaximum(), pre.suprafataNec);
                if (sldSuprafata.getValue() != newSup) sldSuprafata.setValue(newSup);
            }
            if (!btnLockBibliotecari.isSelected()) {
                int newBibl = Math.min(sldBibliotecari.getMaximum(), pre.bibliotecariNec);
                if (sldBibliotecari.getValue() != newBibl) sldBibliotecari.setValue(newBibl);
            }
            if (!btnLockUtilitati.isSelected() && sldUtilitatiPct.getValue() < 100) {
                sldUtilitatiPct.setValue(100);
            }
        }

        int suprafata = sldSuprafata.getValue();
        int utilitatiPct = sldUtilitatiPct.getValue();
        int bibliotecari = sldBibliotecari.getValue();

        RezultatSimulare rez = simuleazaPentruParametri(populatie, potentialPct, f10, f50, f80, a5, a15, a30,
                suprafata, utilitatiPct, bibliotecari, salBibl, salSupr, bugetAds);

        if (rez.supraveghetori != prevSupraveghetori) {
            log("[PERSONAL] Supraveghetori activi: " + rez.supraveghetori + " (1 la 5 bibliotecari).");
            prevSupraveghetori = rez.supraveghetori;
        }

        double bugetLocal = ((Number) spinBugetLocal.getValue()).doubleValue();
        boolean limActiva = btnLimitaBuget.isSelected();
        double plafMax = ((Number) spinPlafonMaxLocal.getValue()).doubleValue();
        double bugetEfectiv = limActiva ? Math.min(bugetLocal, plafMax) : bugetLocal;
        double soldBuget = bugetEfectiv - rez.totalCheltuieliAn;

        boolean isPestePlafon = limActiva && rez.totalCheltuieliAn > plafMax;
        boolean isDeficit = soldBuget < 0;
        if (isDeficit && !prevDeficit) {
            log("[ALERTĂ BUGET] Cheltuielile depășesc bugetul/plafonul localității cu " + nf.format(Math.abs(soldBuget)) + " lei!");
        }
        prevDeficit = isDeficit;

        boolean isNeconform = rez.costMediuCititorLuna > TINTA_LUNARA_PRIMAR;
        if (isNeconform && !prevNeconform) {
            log(String.format("[NECONFORM] Costul a urcat la %.2f lei/cititor/lună (> 10 lei).", rez.costMediuCititorLuna));
        }
        prevNeconform = isNeconform;

        lblSuprafataVal.setText(nf.format(suprafata) + " m² (nec: " + nf.format(rez.suprafataNec) + " | " + rez.nrFiliale + " fil.)");
        lblUtilitatiPctVal.setText(utilitatiPct + "%");
        lblBibliotecariVal.setText(bibliotecari + " bibl. (nec: " + rez.bibliotecariNec + ")"
                + (rez.supraveghetori > 0 ? " +" + rez.supraveghetori + " supr." : ""));
        lblGoogleAdsVal.setText(nf.format(bugetAds) + " lei/an");
        lblGoogleAdsStats.setText(String.format("Ads: %s cl. | CPC: %.2f lei | Conv: %.1f%% | Cheltuit: %s lei",
                formatCompact(rez.totalClickuriAn), rez.cpcMediu, rez.conversieMediePct, formatCompact(rez.totalAdsCheltuitAn)));

        double costCarti = f10 * 10.0 + f50 * 50.0 + f80 * 80.0 + a5 * 5.0 + a15 * 15.0 + a30 * 30.0;
        double costMobilier = Math.ceil(totalFizice / 500.0) * 3500.0;
        double costChirieAn = suprafata * getChiriePerMpLuna(populatie) * 12.0;
        double costITAn = (1500.0 + 1200.0 * Math.ceil((totalFizice + totalAudio) / 2500.0)) * 12.0;

        double sumaTermic = 0, sumaElectric = 0;
        for (int m = 0; m < 12; m++) {
            sumaTermic += rez.costTermic[m];
            sumaElectric += rez.costElectric[m];
        }
        double costSalariiAn = rez.totalCheltuieliAn - (costCarti + costMobilier + costChirieAn + sumaTermic + sumaElectric + costITAn + rez.totalAdsCheltuitAn);

        tableModelLocal.setRowCount(0);
        tableModelLocal.addRow(new Object[]{"Cărți Fizice + Audio", nf.format(costCarti), nf.format(totalFizice) + " fiz. + " + nf.format(totalAudio) + " aud."});
        tableModelLocal.addRow(new Object[]{"Mobilier & Rafturi", nf.format(costMobilier), "CAPEX în Trimestrul I"});
        tableModelLocal.addRow(new Object[]{"Salarii Personal", nf.format(costSalariiAn), bibliotecari + " bibl. + " + rez.supraveghetori + " supr."});
        tableModelLocal.addRow(new Object[]{"Chirie Spații", nf.format(costChirieAn), rez.nrFiliale + " filiale (" + suprafata + " m²)"});
        tableModelLocal.addRow(new Object[]{"Căldură & Răcire (Sinus)", nf.format(sumaTermic), "Vârf iarna, minim primăvara"});
        tableModelLocal.addRow(new Object[]{"Iluminat & Apă", nf.format(sumaElectric), "Zi scurtă iarna + trafic"});
        tableModelLocal.addRow(new Object[]{"IT & Platformă Audio", nf.format(costITAn), "Tranșe la 2.500 vol."});
        tableModelLocal.addRow(new Object[]{"Google Ads (PPC)", nf.format(rez.totalAdsCheltuitAn), nf.format(rez.totalClickuriAn) + " click-uri"});

        String subColor = darkMode ? "#94a3b8" : "#64748b";
        String ecuatieHtml = String.format(
                "<html><div style='text-align:center;'>"
                + "<span style='color:%s; font-size:10px;'>Cărți + Mobilier + Salarii + Chirie + Utilități + IT + Google Ads = Cititori Medii × Lei/Cititor/An</span><br>"
                + "<b>%s lei = %s cititori × %.2f lei/an</b>"
                + "</div></html>",
                subColor,
                nf.format(rez.totalCheltuieliAn),
                nf.format(rez.cititoriMediiLunari),
                rez.costMediuCititorLuna * 12.0
        );
        lblEcuatieLive.setText(ecuatieHtml);

        lblRezultatPrincipal.setText(String.format(
                "Cost mediu: %.2f lei/cititor/lună (%.2f lei/an)   |   Sold local rămas: %s lei",
                rez.costMediuCititorLuna, rez.costMediuCititorLuna * 12.0, nf.format(soldBuget)));

        if (isPestePlafon) {
            lblRezultatPrincipal.setForeground(DANGER);
            lblStatusTinta.setText("DEPĂȘIRE PLAFON MAXIM (" + nf.format(plafMax) + " lei) — NECONFORM!");
            lblStatusTinta.setForeground(DANGER);
        } else if (isDeficit) {
            lblRezultatPrincipal.setForeground(DANGER);
            lblStatusTinta.setText("DEFICIT BUGETAR (" + nf.format(soldBuget) + " lei) — NECONFORM!");
            lblStatusTinta.setForeground(DANGER);
        } else if (isNeconform) {
            lblRezultatPrincipal.setForeground(DANGER);
            lblStatusTinta.setText(String.format("NECONFORM: %.2f lei/lună depășește pragul de 10,00 lei/cititor!", rez.costMediuCititorLuna));
            lblStatusTinta.setForeground(DANGER);
        } else {
            double eficientaPct = ((TINTA_LUNARA_PRIMAR - rez.costMediuCititorLuna) / TINTA_LUNARA_PRIMAR) * 100.0;
            lblRezultatPrincipal.setForeground(SUCCESS);
            lblStatusTinta.setText(String.format("CONFORM (≤ 10 lei/lună) — Eficiență: +%.1f%% față de țintă", eficientaPct));
            lblStatusTinta.setForeground(SUCCESS);
        }

        updateBar(barSpatiu, rez.scorSpatiu);
        updateBar(barUtilitati, rez.scorUtilitati);
        updateBar(barPersonal, rez.scorPersonal);
        int pctBuget = (int) Math.min(100, Math.round((rez.totalCheltuieliAn / Math.max(1.0, bugetEfectiv)) * 100.0));
        barBuget.setValue(pctBuget);
        barBuget.setString(pctBuget + (limActiva ? "% din plafon" : "% din buget"));
        barBuget.setForeground(isDeficit ? DANGER : PRIMARY);

        graficCostCititor.setRezultat(rez); graficCostCititor.repaint();
        graficCheltuieli.setRezultat(rez);  graficCheltuieli.repaint();
        graficUtilitati.setRezultat(rez);   graficUtilitati.repaint();
        graficCititori.setRezultat(rez);    graficCititori.repaint();
        graficTrepte.setRezultat(rez);      graficTrepte.repaint();
        graficSaturatie.setRezultat(rez);   graficSaturatie.repaint();

        isUpdating = false;
    }

    private void updateBar(JProgressBar bar, int val) {
        bar.setValue(val);
        bar.setString(val + "%");
        if (val >= 95) bar.setForeground(SUCCESS);
        else if (val >= 75) bar.setForeground(WARNING);
        else bar.setForeground(DANGER);
    }

    private void optimizeazaBugetLocal() {
        int populatie = ((Number) spinPopulatie.getValue()).intValue();
        int potentialPct = ((Number) spinPenetrarePct.getValue()).intValue();
        double bugetLocal = ((Number) spinBugetLocal.getValue()).doubleValue();
        boolean limActiva = btnLimitaBuget.isSelected();
        double plafMax = ((Number) spinPlafonMaxLocal.getValue()).doubleValue();
        double bugetEfectiv = limActiva ? Math.min(bugetLocal, plafMax) : bugetLocal;

        boolean lockFiz = btnLockFizice.isSelected();
        boolean lockAud = btnLockAudio.isSelected();
        boolean lockSal = btnLockSalarii.isSelected();
        boolean lockSup = btnLockSuprafata.isSelected();
        boolean lockUtil = btnLockUtilitati.isSelected();
        boolean lockBibl = btnLockBibliotecari.isSelected();
        boolean lockAds = btnLockGoogleAds.isSelected();

        int curF10 = ((Number) spinFizic10.getValue()).intValue();
        int curF50 = ((Number) spinFizic50.getValue()).intValue();
        int curF80 = ((Number) spinFizic80.getValue()).intValue();
        int curA5 = ((Number) spinAudio5.getValue()).intValue();
        int curA15 = ((Number) spinAudio15.getValue()).intValue();
        int curA30 = ((Number) spinAudio30.getValue()).intValue();

        double curSalBibl = ((Number) spinSalBibliotecar.getValue()).doubleValue();
        double curSalSupr = ((Number) spinSalSupraveghetor.getValue()).doubleValue();

        int curSup = sldSuprafata.getValue();
        int curUtil = sldUtilitatiPct.getValue();
        int curBibl = sldBibliotecari.getValue();
        int curAds = sldGoogleAds.getValue();

        double factorPop = Math.max(0.2, populatie / 50000.0);
        int stepFiz = Math.max(100, (int) Math.round(250 * factorPop));
        int stepAud = Math.max(50, (int) Math.round(150 * factorPop));

        double bestCost = Double.MAX_VALUE;
        int bestF10 = curF10, bestF50 = curF50, bestF80 = curF80;
        int bestA5 = curA5, bestA15 = curA15, bestA30 = curA30;
        double bestSalBibl = curSalBibl, bestSalSupr = curSalSupr;
        int bestAds = curAds, bestSup = curSup, bestUtil = curUtil, bestBibl = curBibl;
        int bestCititori = 0;
        boolean found = false;

        int baseAds = Math.max(3000, (int) Math.round(12000 * factorPop));
        int[] adsOptions = lockAds
                ? new int[]{curAds}
                : new int[]{0, baseAds / 2, baseAds, baseAds * 2, baseAds * 4, baseAds * 7};

        double[][] salCandidates = lockSal
                ? new double[][]{{curSalBibl, curSalSupr}}
                : new double[][]{
                    {3700.0, 4800.0},
                    {4200.0, 5600.0},
                    {4800.0, 6400.0},
                    {5500.0, 7400.0}
                };

        int startP = lockFiz ? 0 : 2;
        int endP = lockFiz ? 0 : 12;

        for (double[] salPair : salCandidates) {
            double sBibl = salPair[0];
            double sSupr = salPair[1];

            for (int p = startP; p <= endP; p++) {
                int f10 = lockFiz ? curF10 : Math.min(2_000_000, p * stepFiz);
                int f50 = lockFiz ? curF50 : Math.min(2_000_000, (int) (p * stepFiz * 1.1));
                int f80 = lockFiz ? curF80 : Math.min(2_000_000, (int) (p * stepFiz * 0.25));
                long totF = (long) f10 + f50 + f80;

                int nrFil = Math.max(calculeazaFilialeCarti(totF, populatie), calculeazaFilialePopulatie(populatie));
                int supNec = calculeazaSuprafataNecesara(totF, nrFil);
                int sup = lockSup ? curSup : Math.min(sldSuprafata.getMaximum(), supNec);
                int util = lockUtil ? curUtil : 100;

                for (int a = 0; a <= (lockAud ? 0 : 8); a++) {
                    int a5 = lockAud ? curA5 : Math.min(2_000_000, a * stepAud);
                    int a15 = lockAud ? curA15 : Math.min(2_000_000, a * stepAud);
                    int a30 = lockAud ? curA30 : Math.min(2_000_000, (int) (a * stepAud * 0.4));

                    for (int adsRaw : adsOptions) {
                        int ads = lockAds ? curAds : Math.max(0, Math.min(sldGoogleAds.getMaximum(), adsRaw));
                        int biblNec = calculeazaBibliotecariNecesari(totF, nrFil, (int) (populatie * 0.08));
                        int bibl = lockBibl ? curBibl : Math.min(sldBibliotecari.getMaximum(), biblNec);

                        RezultatSimulare r = simuleazaPentruParametri(populatie, potentialPct, f10, f50, f80, a5, a15, a30, sup, util, bibl, sBibl, sSupr, ads);

                        boolean sanatateOk = (lockSup || r.scorSpatiu >= 95)
                                          && (lockBibl || r.scorPersonal >= 95)
                                          && (lockUtil || r.scorUtilitati >= 95);

                        if (sanatateOk && r.totalCheltuieliAn <= bugetEfectiv && r.costMediuCititorLuna < bestCost) {
                            found = true;
                            bestCost = r.costMediuCititorLuna;
                            bestCititori = r.cititoriMediiLunari;
                            bestF10 = f10; bestF50 = f50; bestF80 = f80;
                            bestA5 = a5; bestA15 = a15; bestA30 = a30;
                            bestSalBibl = sBibl; bestSalSupr = sSupr;
                            bestAds = ads;
                            bestSup = sup; bestUtil = util; bestBibl = bibl;
                        }
                    }
                }
            }
        }

        if (!found) {
            log("[OPTIMIZARE] Buget/plafon local insuficient pentru o bibliotecă sănătoasă (≥95%) cu restricțiile curente.");
            return;
        }

        isUpdating = true;
        if (!lockFiz) {
            spinFizic10.setValue(bestF10);
            spinFizic50.setValue(bestF50);
            spinFizic80.setValue(bestF80);
        }
        if (!lockAud) {
            spinAudio5.setValue(bestA5);
            spinAudio15.setValue(bestA15);
            spinAudio30.setValue(bestA30);
        }
        if (!lockSal) {
            spinSalBibliotecar.setValue((int) Math.round(bestSalBibl));
            spinSalSupraveghetor.setValue((int) Math.round(bestSalSupr));
        }
        if (!lockAds) sldGoogleAds.setValue(bestAds);
        if (!lockSup) sldSuprafata.setValue(bestSup);
        if (!lockUtil) sldUtilitatiPct.setValue(bestUtil);
        if (!lockBibl) sldBibliotecari.setValue(bestBibl);
        isUpdating = false;

        log(String.format("[OPTIMIZARE] Minim găsit: %.2f lei/cititor/lună (%s cititori | Sal: %s lei | Ads: %s lei) — %s",
                bestCost, nf.format(bestCititori), nf.format(bestSalBibl), nf.format(bestAds),
                bestCost <= TINTA_LUNARA_PRIMAR ? "CONFORM" : "NECONFORM (>10 lei)"));
        recalculeaza(false);
    }

    // --- GRAFIC COMPARATIV NAȚIONAL (TAB 2) ---
    private class GraficComparatieNationalPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            setBackground(bgCard());
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (portofoliu.isEmpty()) {
                g2.setColor(textMuted());
                g2.setFont(new Font("SansSerif", Font.ITALIC, 12));
                g2.drawString("Adaugă localități din Harta României pentru a vedea comparația costului per cititor.", 24, getHeight() / 2);
                g2.dispose();
                return;
            }

            List<OrasPortofoliu> sorted = new ArrayList<>(portofoliu);
            sorted.sort(Comparator.comparingDouble(o -> o.ultimulRezultat != null ? o.ultimulRezultat.costMediuCititorLuna : 999));
            int count = Math.min(18, sorted.size());

            int padL = 44, padR = 20, padT = 18, padB = 34;
            int w = getWidth() - padL - padR;
            int h = getHeight() - padT - padB;
            if (w <= 20 || h <= 20) {
                g2.dispose();
                return;
            }

            double maxCost = 14.0;
            for (int i = 0; i < count; i++) {
                if (sorted.get(i).ultimulRezultat != null) {
                    maxCost = Math.max(maxCost, sorted.get(i).ultimulRezultat.costMediuCititorLuna * 1.15);
                }
            }

            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            for (int s = 0; s <= 2; s++) {
                int y = padT + h - (int) (h * (s / 2.0));
                g2.setColor(gridLine());
                g2.drawLine(padL, y, padL + w, y);
                g2.setColor(textMuted());
                g2.drawString(String.format("%.0f lei", maxCost * (s / 2.0)), 4, y + 4);
            }

            int yPrag = padT + h - (int) ((10.0 / maxCost) * h);
            Stroke old = g2.getStroke();
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 4}, 0));
            g2.setColor(DANGER);
            g2.drawLine(padL, yPrag, padL + w, yPrag);
            g2.setStroke(old);

            int slotW = w / count;
            int barW = Math.max(12, Math.min(44, slotW - 10));

            for (int i = 0; i < count; i++) {
                OrasPortofoliu o = sorted.get(i);
                double cost = (o.ultimulRezultat != null) ? o.ultimulRezultat.costMediuCititorLuna : 0;
                int barH = (int) Math.min(h, (cost / maxCost) * h);
                int x = padL + i * slotW + (slotW - barW) / 2;
                int y = padT + h - barH;

                g2.setColor(cost <= TINTA_LUNARA_PRIMAR ? SUCCESS : DANGER);
                g2.fillRoundRect(x, y, barW, barH, 6, 6);

                g2.setColor(textDark());
                g2.setFont(new Font("SansSerif", Font.BOLD, 9));
                g2.drawString(String.format("%.1f", cost), x + 2, Math.max(padT + 10, y - 3));

                String shortName = o.nume.length() > 7 ? o.nume.substring(0, 6) + "." : o.nume;
                g2.setColor(textMuted());
                g2.drawString(shortName, x, padT + h + 14);
            }

            g2.dispose();
        }
    }

    // --- PANOURI GRAFICE ANUALE ---
    private class GraficAnualPanel extends JPanel {
        private RezultatSimulare rez;
        private final int modAfisare;
        private int hoveredLuna = -1;

        public GraficAnualPanel(int modAfisare) {
            this.modAfisare = modAfisare;
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int padL = 48, padR = 16;
                    int w = getWidth() - padL - padR;
                    if (w <= 0) return;
                    int relX = e.getX() - padL;
                    if (relX < -10 || relX > w + 10) {
                        if (hoveredLuna != -1) {
                            hoveredLuna = -1;
                            repaint();
                        }
                        return;
                    }
                    int idx = Math.max(0, Math.min(11, (int) Math.round((double) relX / w * 11.0)));
                    if (idx != hoveredLuna) {
                        hoveredLuna = idx;
                        repaint();
                    }
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    hoveredLuna = -1;
                    repaint();
                }
            });
        }

        public void setRezultat(RezultatSimulare rez) {
            this.rez = rez;
        }

        @Override
        protected void paintComponent(Graphics g) {
            setBackground(bgCard());
            super.paintComponent(g);
            if (rez == null) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padL = 48, padR = 16, padT = 24, padB = 26;
            int w = getWidth() - padL - padR;
            int h = getHeight() - padT - padB;
            if (w <= 15 || h <= 15) {
                g2.dispose();
                return;
            }

            double[] serie1 = new double[12];
            double[] serie2 = null;
            String nume1 = "", nume2 = "";
            Color col1 = PRIMARY;
            Color col2 = SUCCESS;
            double maxVal = 1.0;

            if (modAfisare == 0) {
                serie1 = rez.costPerCititor;
                nume1 = "Lei/cititor";
                col1 = darkMode ? new Color(96, 165, 250) : PRIMARY;
                maxVal = 13.0;
                for (double v : serie1) maxVal = Math.max(maxVal, v * 1.15);
            } else if (modAfisare == 1) {
                serie1 = rez.cheltuieliTotale;
                nume1 = "Cheltuieli (lei)";
                col1 = new Color(168, 85, 247);
                for (double v : serie1) maxVal = Math.max(maxVal, v * 1.15);
            } else if (modAfisare == 2) {
                serie1 = rez.costTermic;
                serie2 = rez.costElectric;
                nume1 = "Căldură";
                nume2 = "Lumină/Apă";
                col1 = DANGER;
                col2 = WARNING;
                for (int i = 0; i < 12; i++) {
                    maxVal = Math.max(maxVal, Math.max(serie1[i], serie2[i]) * 1.2);
                }
            } else {
                for (int i = 0; i < 12; i++) serie1[i] = rez.cititoriActivi[i];
                serie2 = new double[12];
                for (int i = 0; i < 12; i++) serie2[i] = rez.cititoriDinAds[i];
                nume1 = "Total cititori";
                nume2 = "Din Ads";
                col1 = SUCCESS;
                col2 = new Color(14, 165, 233);
                for (double v : serie1) maxVal = Math.max(maxVal, v * 1.2);
            }

            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            for (int step = 0; step <= 4; step++) {
                int y = padT + h - (int) Math.round(h * (step / 4.0));
                g2.setColor(gridLine());
                g2.drawLine(padL, y, padL + w, y);
                double val = maxVal * (step / 4.0);
                g2.setColor(textMuted());
                String txt = (modAfisare == 0) ? String.format("%.1f", val) : formatCompact(val);
                g2.drawString(txt, 4, y + 4);
            }

            if (modAfisare == 0 && maxVal >= 10.0) {
                int yLimit = padT + h - (int) Math.round((10.0 / maxVal) * h);
                Stroke old = g2.getStroke();
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 4}, 0));
                g2.setColor(DANGER);
                g2.drawLine(padL, yLimit, padL + w, yLimit);
                g2.drawString("Prag 10 lei", padL + w - 58, yLimit - 4);
                g2.setStroke(old);
            }

            for (int i = 0; i < 12; i++) {
                int x = padL + (int) Math.round((double) i / 11.0 * w);
                g2.setColor(textMuted());
                g2.drawString(LUNI[i], x - 10, padT + h + 16);
            }

            drawSeries(g2, serie1, maxVal, padL, padT, w, h, col1, true);
            if (serie2 != null) {
                drawSeries(g2, serie2, maxVal, padL, padT, w, h, col2, false);
            }

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(col1);
            g2.fillRect(padL + 2, 5, 10, 10);
            g2.drawString(nume1, padL + 16, 14);
            if (serie2 != null) {
                g2.setColor(col2);
                g2.fillRect(padL + 120, 5, 10, 10);
                g2.drawString(nume2, padL + 134, 14);
            }

            if (hoveredLuna >= 0 && hoveredLuna < 12) {
                int x = padL + (int) Math.round((double) hoveredLuna / 11.0 * w);
                g2.setColor(new Color(148, 163, 184, 160));
                g2.drawLine(x, padT, x, padT + h);

                String line1, line2;
                if (modAfisare == 0) {
                    line1 = String.format("%s: %.2f lei/cititor", LUNI[hoveredLuna], rez.costPerCititor[hoveredLuna]);
                    line2 = "Cititori activi: " + nf.format(rez.cititoriActivi[hoveredLuna]);
                } else if (modAfisare == 1) {
                    line1 = LUNI[hoveredLuna] + ": " + nf.format(Math.round(rez.cheltuieliTotale[hoveredLuna])) + " lei";
                    line2 = (hoveredLuna < 3) ? "CAPEX Trim. I + OPEX" : "OPEX lunar";
                } else if (modAfisare == 2) {
                    line1 = LUNI[hoveredLuna] + " Căldură: " + nf.format(Math.round(rez.costTermic[hoveredLuna])) + " lei";
                    line2 = "Lumină/Apă: " + nf.format(Math.round(rez.costElectric[hoveredLuna])) + " lei";
                } else {
                    line1 = LUNI[hoveredLuna] + " Total: " + nf.format(rez.cititoriActivi[hoveredLuna]) + " cititori";
                    line2 = "Din Ads: +" + nf.format(rez.cititoriDinAds[hoveredLuna]) + " (" + nf.format(rez.clickuriAds[hoveredLuna]) + " cl.)";
                }

                int boxW = 165, boxH = 38;
                int boxX = Math.min(padL + w - boxW, Math.max(padL, x - boxW / 2));
                int boxY = padT + 6;
                g2.setColor(new Color(15, 23, 42, 235));
                g2.fillRoundRect(boxX, boxY, boxW, boxH, 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 10));
                g2.drawString(line1, boxX + 8, boxY + 15);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                g2.drawString(line2, boxX + 8, boxY + 30);
            }

            g2.dispose();
        }

        private void drawSeries(Graphics2D g2, double[] data, double maxVal, int padL, int padT, int w, int h,
                                Color color, boolean fillArea) {
            Path2D path = new Path2D.Double();
            Path2D area = new Path2D.Double();
            for (int i = 0; i < 12; i++) {
                double x = padL + ((double) i / 11.0) * w;
                double y = padT + h - (data[i] / maxVal) * h;
                if (i == 0) {
                    path.moveTo(x, y);
                    area.moveTo(x, padT + h);
                    area.lineTo(x, y);
                } else {
                    path.lineTo(x, y);
                    area.lineTo(x, y);
                }
            }
            if (fillArea) {
                area.lineTo(padL + w, padT + h);
                area.closePath();
                g2.setPaint(new GradientPaint(0, padT, new Color(color.getRed(), color.getGreen(), color.getBlue(), 55),
                        0, padT + h, new Color(color.getRed(), color.getGreen(), color.getBlue(), 4)));
                g2.fill(area);
            }
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(path);

            for (int i = 0; i < 12; i++) {
                double x = padL + ((double) i / 11.0) * w;
                double y = padT + h - (data[i] / maxVal) * h;
                double r = (i == hoveredLuna) ? 5.0 : 3.2;
                g2.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
            }
        }
    }

    private class GraficTreptePanel extends JPanel {
        private RezultatSimulare rez;

        public void setRezultat(RezultatSimulare rez) {
            this.rez = rez;
        }

        @Override
        protected void paintComponent(Graphics g) {
            setBackground(bgCard());
            super.paintComponent(g);
            if (rez == null) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padL = 46, padR = 16, padT = 24, padB = 26;
            int w = getWidth() - padL - padR;
            int h = getHeight() - padT - padB;
            if (w <= 15 || h <= 15) {
                g2.dispose();
                return;
            }

            double cap = rez.capFiliala;
            double maxBooks = Math.max(cap * 6.0, Math.max(rez.totalFizice * 1.4, 6000.0));
            int maxFilCarti = Math.max(6, (int) Math.ceil(maxBooks / cap));
            int maxFilTotal = Math.max(maxFilCarti, rez.nrFilialePop + 1);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            int stepFil = Math.max(1, maxFilTotal / 4);
            for (int f = 0; f <= maxFilTotal; f += stepFil) {
                int y = padT + h - (int) Math.round((double) f / maxFilTotal * h);
                g2.setColor(gridLine());
                g2.drawLine(padL, y, padL + w, y);
                g2.setColor(textMuted());
                g2.drawString(formatCompact(f) + " fil.", 4, y + 4);
            }

            for (int step = 0; step <= 4; step++) {
                double books = maxBooks * (step / 4.0);
                int x = padL + (int) Math.round(w * (step / 4.0));
                g2.setColor(textMuted());
                g2.drawString(formatCompact(books), x - 12, padT + h + 16);
            }

            if (rez.nrFilialePop > 1) {
                int yPop = padT + h - (int) Math.round((double) rez.nrFilialePop / maxFilTotal * h);
                Stroke old = g2.getStroke();
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 4}, 0));
                g2.setColor(DANGER);
                g2.drawLine(padL, yPop, padL + w, yPop);
                g2.drawString("Prag populație: " + rez.nrFilialePop + " fil.", padL + w - 120, Math.max(padT + 12, yPop - 4));
                g2.setStroke(old);
            }

            Path2D stepPath = new Path2D.Double();
            int steps = 220;
            for (int i = 0; i <= steps; i++) {
                double books = maxBooks * ((double) i / steps);
                int fil = Math.max(1, (int) Math.ceil(books / cap));
                double x = padL + ((double) i / steps) * w;
                double y = padT + h - ((double) fil / maxFilTotal) * h;
                if (i == 0) stepPath.moveTo(x, y);
                else stepPath.lineTo(x, y);
            }
            g2.setColor(new Color(14, 165, 233));
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(stepPath);

            double curX = padL + Math.min(1.0, (double) rez.totalFizice / maxBooks) * w;
            double curY = padT + h - ((double) rez.nrFilialeCarti / maxFilTotal) * h;
            g2.setColor(DANGER);
            g2.fill(new Ellipse2D.Double(curX - 5.0, curY - 5.0, 10, 10));

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(textDark());
            g2.drawString(String.format("Stoc: %s cărți fizice -> %d filiale stoc / %d filiale total (capacitate %s cărți/filială)",
                    nf.format(rez.totalFizice), rez.nrFilialeCarti, rez.nrFiliale, nf.format(Math.round(cap))), padL + 2, 14);

            g2.dispose();
        }
    }

    private class GraficSaturatiePanel extends JPanel {
        private RezultatSimulare rez;

        public void setRezultat(RezultatSimulare rez) {
            this.rez = rez;
        }

        @Override
        protected void paintComponent(Graphics g) {
            setBackground(bgCard());
            super.paintComponent(g);
            if (rez == null) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padL = 48, padR = 16, padT = 24, padB = 26;
            int w = getWidth() - padL - padR;
            int h = getHeight() - padT - padB;
            if (w <= 15 || h <= 15) {
                g2.dispose();
                return;
            }

            double k = Math.max(1500.0, rez.kSaturatieTotal);
            double maxScore = Math.max(k * 3.2, rez.scorTotalCarti * 1.25);
            double maxCit = rez.plafonCititoriOras;

            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            for (int step = 0; step <= 4; step++) {
                int y = padT + h - (int) Math.round(h * (step / 4.0));
                g2.setColor(gridLine());
                g2.drawLine(padL, y, padL + w, y);
                g2.setColor(textMuted());
                g2.drawString(formatCompact(maxCit * (step / 4.0)), 4, y + 4);
            }

            for (int step = 0; step <= 4; step++) {
                int x = padL + (int) Math.round(w * (step / 4.0));
                g2.setColor(textMuted());
                g2.drawString(formatCompact(maxScore * (step / 4.0)), x - 12, padT + h + 16);
            }

            Path2D curve = new Path2D.Double();
            int pts = 100;
            for (int i = 0; i <= pts; i++) {
                double sc = maxScore * ((double) i / pts);
                double cit = maxCit * (1.0 - Math.exp(-sc / k));
                double x = padL + ((double) i / pts) * w;
                double y = padT + h - (cit / maxCit) * h;
                if (i == 0) curve.moveTo(x, y);
                else curve.lineTo(x, y);
            }
            g2.setColor(new Color(234, 88, 12));
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(curve);

            double curCit = maxCit * (1.0 - Math.exp(-rez.scorTotalCarti / k));
            double curX = padL + Math.min(1.0, rez.scorTotalCarti / maxScore) * w;
            double curY = padT + h - (curCit / maxCit) * h;
            g2.setColor(darkMode ? new Color(96, 165, 250) : PRIMARY);
            g2.fill(new Ellipse2D.Double(curX - 5.0, curY - 5.0, 10, 10));

            double satPct = (1.0 - Math.exp(-rez.scorTotalCarti / k)) * 100.0;
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(textDark());
            g2.drawString(String.format("Saturație ofertă: %.1f%% (plafon potențial: %s cititori)", satPct, nf.format(Math.round(maxCit))), padL + 2, 14);

            g2.dispose();
        }
    }

    private String formatCompact(double val) {
        if (val >= 1_000_000_000) return String.format("%.1fB", val / 1_000_000_000.0);
        if (val >= 1_000_000) return String.format("%.1fM", val / 1_000_000.0);
        if (val >= 1_000) return String.format("%.0fk", val / 1_000.0);
        return String.valueOf(Math.round(val));
    }

    private static class LockIcon implements Icon {
        private final boolean locked;

        public LockIcon(boolean locked) {
            this.locked = locked;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(1.6f));
            g2.setColor(locked ? DANGER : textMuted());

            if (locked) {
                g2.drawArc(x + 4, y + 1, 6, 7, 0, 180);
                g2.drawLine(x + 4, y + 4, x + 4, y + 7);
                g2.drawLine(x + 10, y + 4, x + 10, y + 7);
            } else {
                g2.drawArc(x + 6, y + 0, 6, 7, 0, 180);
                g2.drawLine(x + 12, y + 3, x + 12, y + 7);
            }

            g2.fillRoundRect(x + 2, y + 7, 10, 7, 3, 3);
            g2.setColor(Color.WHITE);
            g2.fillOval(x + 6, y + 9, 2, 3);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 15;
        }

        @Override
        public int getIconHeight() {
            return 15;
        }
    }

    public static void main(String[] args) {
        FlatMacLightLaf.setup();
        SwingUtilities.invokeLater(() -> new SimulatorBugetBiblioteca().setVisible(true));
    }
}
