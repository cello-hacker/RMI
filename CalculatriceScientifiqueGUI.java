import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import java.rmi.registry.*;

public class CalculatriceScientifiqueGUI extends JFrame implements ActionListener, KeyListener {

    // ── Palette Forge ──────────────────────────────────────────────────────
    static final Color BG0=new Color(10,7,4),BG1=new Color(16,11,7),BG2=new Color(22,16,10),
        BG3=new Color(30,22,14),BG4=new Color(40,30,18),SBG=new Color(9,6,3);
    static final Color AMBER=new Color(255,184,0),GOLD=new Color(255,149,0),
        EMBER=new Color(255,85,25),LAVA=new Color(218,35,18),ROSE=new Color(255,100,100),
        TEAL=new Color(0,200,160),ICE=new Color(100,195,255),LILAC=new Color(175,135,255),
        MINT=new Color(52,211,153);
    static final Color T1=new Color(245,237,218),T2=new Color(175,158,125),
        T3=new Color(95,82,62),T4=new Color(42,35,24);
    static final Color BN=new Color(26,20,12),BO=new Color(40,18,8),BF=new Color(16,18,38),
        BE=new Color(8,44,36),BC=new Color(48,10,8),BV=new Color(18,36,22),BS=new Color(34,14,52);

    // ── Fonts ──────────────────────────────────────────────────────────────
    static final Font FD1=new Font("JetBrains Mono",Font.BOLD,46),FD2=new Font("Consolas",Font.BOLD,44),
        FEX=new Font("Segoe UI",Font.PLAIN,14),FBT=new Font("Segoe UI Symbol",Font.BOLD,12),
        FLB=new Font("Segoe UI",Font.PLAIN,12),FLB2=new Font("Segoe UI",Font.BOLD,12),
        FFD=new Font("Segoe UI",Font.PLAIN,13),
        FMN=new Font("JetBrains Mono",Font.PLAIN,12),FMN2=new Font("Consolas",Font.PLAIN,12);

    // ── RMI ────────────────────────────────────────────────────────────────
    private CalculServiceBasic    svcB;
    private CalculServiceAdvanced svcA;
    private boolean connB=false, connA=false;

    // ── UI ─────────────────────────────────────────────────────────────────
    private JTextField  tfDisplay, tfExpr;
    private JLabel      lblHistory;
    private CardLayout  cards;
    private JPanel      deck;
    private ForgeSidebar sidebar;

    // ── Matrices ───────────────────────────────────────────────────────────
    private JPanel panMatA,panMatB;
    private JTextField[][] mA,mB;
    private JTextArea taMatResult;

    // ── Système ────────────────────────────────────────────────────────────
    private JPanel panSysA,panSysB;
    private JTextField[][] sysAFields;
    private JTextField[] sysBFields;
    private JTextArea taSysResult;

    // ── Optimisation ───────────────────────────────────────────────────────
    private int optNV=2,optNC=2;
    private JTextField[] optObj; private JTextField[][] optCon;
    @SuppressWarnings("rawtypes") private JComboBox[] optOps;
    private JTextField[] optRhs;
    private JRadioButton optMax,optMin; private JCheckBox optInt;
    private JTextArea taOpt; private JPanel panOptGrid;

    // ── Programmation ──────────────────────────────────────────────────────
    private Map<String,Double> vars=new LinkedHashMap<>();
    private JTextArea taProgram,taVarList;

    // ── Historique calculatrice ────────────────────────────────────────────
    private final List<String[]> history = new ArrayList<>(); // [expr, result]
    private HistoryPanel histPanel;

    // ── Grapheur ───────────────────────────────────────────────────────────
    private GraphCanvas graphCanvas;
    private JTextField  tfFunc,tfGXMin,tfGXMax;
    private JSpinner    spGPts;
    private JTextArea   taGraphRes;
    private JLabel      lblGraphStatus;
    private JCheckBox   cbD1,cbD2;
    private String     hostServerBasic="localhost", hostServerAdvanced="localhost";
    private int portServerBasic=1099, portServerAdvanced=1100;
    // ══════════════════════════════════════════════════════════════════════
    public CalculatriceScientifiqueGUI() {
        connectRMI();
        setTitle("⚒  Calculatrice Scientifique");
        setSize(1250,870); setMinimumSize(new Dimension(980,700));
        setLocationRelativeTo(null); setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BG0); setLayout(new BorderLayout());

        sidebar=new ForgeSidebar(new String[]{
            "🧮  Calculatrice","⬛  Matrices","🔗  Systèmes",
            "📊  Optimisation","🔄  Conversions","📝  Programmation","📈  Grapheur"},
            connB,connA);
        sidebar.addPropertyChangeListener("tab",e->cards.show(deck,String.valueOf(e.getNewValue())));
        add(sidebar,BorderLayout.WEST);

        cards=new CardLayout();
        deck=new JPanel(cards){@Override protected void paintComponent(Graphics g){paintBG((Graphics2D)g);}};
        deck.add(buildCalcTab(),"0");  deck.add(buildMatTab(),"1");  deck.add(buildSysTab(),"2");
        deck.add(buildOptTab(),"3");   deck.add(buildConvTab(),"4"); deck.add(buildProgTab(),"5");
        deck.add(buildGraphTab(),"6");
        add(deck,BorderLayout.CENTER);
        add(buildStatus(),BorderLayout.SOUTH);
        setVisible(true);
    }

    private void connectRMI(){
        try{Registry r=LocateRegistry.getRegistry(hostServerBasic,portServerBasic);svcB=(CalculServiceBasic)r.lookup("CalculServiceBasic");connB=true;}catch(Exception ignored){}
        try{Registry r=LocateRegistry.getRegistry(hostServerAdvanced,portServerAdvanced);svcA=(CalculServiceAdvanced)r.lookup("CalculServiceAdvanced");connA=true;}catch(Exception ignored){}
        if(!connB&&!connA) JOptionPane.showMessageDialog(null,"<html><b>Aucun serveur RMI.</b><br>Lancez ServeurBasic (1099) et/ou ServeurAdvanced (1100).</html>","RMI",JOptionPane.WARNING_MESSAGE);
    }

    private void paintBG(Graphics2D g2){int W=deck.getWidth(),H=deck.getHeight();g2.setColor(BG1);g2.fillRect(0,0,W,H);orb(g2,-50,H-80,400,GOLD,.10f);orb(g2,W/2-160,-40,350,AMBER,.07f);orb(g2,W-70,H/2-80,320,EMBER,.05f);}
    private void orb(Graphics2D g2,int cx,int cy,int r,Color c,float a){RadialGradientPaint rg=new RadialGradientPaint(new Point2D.Float(cx+r,cy+r),r,new float[]{0f,1f},new Color[]{new Color(c.getRed(),c.getGreen(),c.getBlue(),(int)(a*255)),new Color(c.getRed(),c.getGreen(),c.getBlue(),0)});g2.setPaint(rg);g2.fillOval(cx,cy,r*2,r*2);}

    private JPanel buildStatus(){JPanel p=new JPanel(new BorderLayout()){@Override protected void paintComponent(Graphics g){g.setColor(SBG);g.fillRect(0,0,getWidth(),getHeight());g.setColor(T4);g.drawLine(0,0,getWidth(),0);}};p.setPreferredSize(new Dimension(0,24));p.setBorder(new EmptyBorder(0,14,0,14));JLabel l=new JLabel("Basic:"+(connB?"✔  [+,−,×,÷ → svcB]":"-")+"  ·  Advanced:"+(connA?"✔":"-")+"  ·  "+new java.util.Date());l.setFont(new Font("Segoe UI Emoji",Font.PLAIN,10));l.setForeground(T3);p.add(l,BorderLayout.WEST);return p;}

    // ══════════════════════════════════════════════════════════════════════
    //  TAB 0 — CALCULATRICE
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buildCalcTab(){
        JPanel root=tp(new BorderLayout(10,10));
        root.setBorder(new EmptyBorder(14,14,14,14));

        // Centre : display + grille
        JPanel center=tp(new BorderLayout(10,10));
        center.add(buildDisplay(),BorderLayout.NORTH);
        center.add(buildGrid(),   BorderLayout.CENTER);

        // Droite : panneau historique (240 px)
        histPanel = new HistoryPanel();
        histPanel.setPreferredSize(new Dimension(240,0));

        root.add(center,   BorderLayout.CENTER);
        root.add(histPanel,BorderLayout.EAST);
        return root;
    }
    private JPanel buildDisplay(){
        ForgeCard p=new ForgeCard();p.setLayout(new BorderLayout(4,8));p.setBorder(new EmptyBorder(16,20,16,20));
        JPanel er=new JPanel(new BorderLayout(8,0));er.setOpaque(false);
        JLabel fx=new JLabel("ƒ(x)");fx.setFont(FLB2);fx.setForeground(T3);fx.setBorder(new EmptyBorder(0,0,0,8));
        tfExpr=fld(FEX);tfExpr.addKeyListener(this);tfExpr.addActionListener(e->evaluate());
        er.add(fx,BorderLayout.WEST);er.add(tfExpr,BorderLayout.CENTER);
        // RMI routing indicator
       
        lblHistory=new JLabel(" ");lblHistory.setFont(new Font("Segoe UI Emoji",Font.ITALIC,11));lblHistory.setForeground(T3);lblHistory.setHorizontalAlignment(SwingConstants.RIGHT);
        Font df;try{df=FD1.canDisplay('0')?FD1:FD2;}catch(Exception e){df=FD2;}
        tfDisplay=new JTextField("0");tfDisplay.setEditable(false);tfDisplay.setHorizontalAlignment(JTextField.RIGHT);
        tfDisplay.setFont(df);tfDisplay.setBackground(BG2);tfDisplay.setForeground(AMBER);
        tfDisplay.setBorder(new EmptyBorder(8,0,4,0));tfDisplay.setCaretColor(new Color(0,0,0,0));
        JPanel topRow=tp(new BorderLayout(8,0));topRow.add(er,BorderLayout.CENTER);
        p.add(topRow,BorderLayout.NORTH);p.add(lblHistory,BorderLayout.CENTER);p.add(tfDisplay,BorderLayout.SOUTH);return p;
    }
    private JPanel buildGrid(){JPanel g=new JPanel(new GridLayout(8,6,6,6));g.setOpaque(false);
        fn(g,"sin","sin(");fn(g,"cos","cos(");fn(g,"tan","tan(");fn(g,"sinh","sinh(");fn(g,"cosh","cosh(");fn(g,"tanh","tanh(");
        fn(g,"log","log(");fn(g,"ln","ln(");fn(g,"√","sqrt(");fn(g,"x²","^2");fn(g,"x³","^3");op(g,"^","^");
        nb(g,"7");nb(g,"8");nb(g,"9");op(g,"÷","/");fn(g,"π","π");fn(g,"e","e");
        nb(g,"4");nb(g,"5");nb(g,"6");op(g,"×","*");op(g,"(","(");op(g,")",")");
        nb(g,"1");nb(g,"2");nb(g,"3");op(g,"+","+");op(g,"-","-");sp(g,"PGCD");
        nb(g,"±");nb(g,"0");nb(g,".");nb(g,"%");nb(g,"1/x");sp(g,"PPCM");
        cv(g,"°C→F");cv(g,"km→mi");cv(g,"kg→lbs");cv(g,"L→gal");cv(g,"m/s→km/h");cv(g,"Pa→bar");
        eb(g,"⌫",BC,LAVA,false);eb(g,"C",BC,LAVA,false);nb(g,"( )");cv(g,"N→kgf");cv(g,"s→min");eb(g,"=",BE,TEAL,true);
        return g;
    }
    private void nb(JPanel p,String l){eb(p,l,l,BN,T1,false);}
    private void op(JPanel p,String l,String c){eb(p,l,c,BO,GOLD,false);}
    private void fn(JPanel p,String l,String c){eb(p,l,c,BF,ICE,false);}
    private void sp(JPanel p,String l){eb(p,l,l,BS,LILAC,false);}
    private void cv(JPanel p,String l){eb(p,l,l,BV,TEAL,false);}
    private void eb(JPanel p,String l,Color bg,Color fg,boolean g){eb(p,l,l,bg,fg,g);}
    private void eb(JPanel p,String lbl,String cmd,Color bg,Color fg,boolean g){EmberButton b=new EmberButton(lbl,bg,fg,g);b.setActionCommand(cmd);b.addActionListener(this);p.add(b);}

    @Override public void actionPerformed(ActionEvent e){
        String cmd=e.getActionCommand(),cur=tfExpr.getText();
        if(cmd.matches("[0-9.]")){tfExpr.setText(cur+cmd);return;}
        if(cmd.matches("[+\\-*/^]")){tfExpr.setText(cur+cmd);return;}
        if(cmd.endsWith("(")){tfExpr.setText(cur+cmd);return;}
        if(cmd.equals(")")){tfExpr.setText(cur+cmd);return;}
        if(cmd.equals("^2")||cmd.equals("^3")){tfExpr.setText(cur+cmd);return;}
        switch(cmd){
            case"π":tfExpr.setText(cur+Math.PI);break;case"e":tfExpr.setText(cur+Math.E);break;
            case"±":{String s=tfExpr.getText();tfExpr.setText(s.startsWith("-")?s.substring(1):"-"+s);}break;
            case"%":tfExpr.setText(cur+"/100");break;case"1/x":tfExpr.setText("1/("+cur+")");break;
            case"( )":autoP();break;case"⌫":if(!cur.isEmpty())tfExpr.setText(cur.substring(0,cur.length()-1));break;
            case"C":tfExpr.setText("");tfDisplay.setText("0");lblHistory.setText(" ");break;
            case"=":evaluate();break;case"PGCD":case"PPCM":gcdlcm(cmd);break;
            default:if(cmd.contains("→"))doConv(cmd);
        }
    }
    private void autoP(){String s=tfExpr.getText();long o=s.chars().filter(c->c=='(').count(),cl=s.chars().filter(c->c==')').count();tfExpr.setText(s+(o>cl?")":"("));}
    private void doConv(String t){String raw=JOptionPane.showInputDialog(this,"Valeur ("+t+") :");if(raw==null||raw.isBlank())return;try{double v=Double.parseDouble(raw.trim()),r;String d;switch(t){case"°C→F":r=v*9.0/5+32;d=v+"°C = "+f4(r)+"°F";break;case"km→mi":r=v/1.60934;d=v+" km = "+f4(r)+" mi";break;case"kg→lbs":r=v*2.20462;d=v+" kg = "+f4(r)+" lbs";break;case"L→gal":r=v/3.78541;d=v+" L = "+f4(r)+" gal";break;case"s→min":r=v/60;d=v+" s = "+f4(r)+" min";break;case"m/s→km/h":r=v*3.6;d=v+" m/s = "+f4(r)+" km/h";break;case"Pa→bar":r=v/100000;d=v+" Pa = "+f6(r)+" bar";break;case"N→kgf":r=v/9.80665;d=v+" N = "+f4(r)+" kgf";break;default:return;}tfDisplay.setText(d);lblHistory.setText("Conv : "+t);}catch(NumberFormatException ex){tfDisplay.setText("Valeur invalide");}}
    private void gcdlcm(String op){if(!connB){noSrv("ServeurBasic");return;}try{String s1=JOptionPane.showInputDialog(this,"a :"),s2=JOptionPane.showInputDialog(this,"b :");if(s1==null||s2==null)return;int a=Integer.parseInt(s1.trim()),b=Integer.parseInt(s2.trim());int res=op.equals("PGCD")?svcB.pgcd(a,b):svcB.ppcm(a,b);tfDisplay.setText(op+"("+a+","+b+") = "+res);lblHistory.setText(op);}catch(Exception ex){tfDisplay.setText("Erreur : "+ex.getMessage());}}
    private void evaluate(){
        String ex=tfExpr.getText().trim(); if(ex.isEmpty()) return;
        if(!connB){ noSrv("ServeurBasic"); return; }
        try {
            double r=parseExpr(ex.replaceAll("\\s+",""),new int[]{0});
            String res=fmtR(r);
            lblHistory.setText(ex+" =");
            tfDisplay.setText(res);
            // ── Enregistrer dans l'historique ──────────────────────────
            history.add(0, new String[]{ex, res});   // plus récent en haut
            if(history.size()>100) history.remove(history.size()-1);
            histPanel.refresh();
        } catch(Exception ex2){ tfDisplay.setText("Erreur : "+ex2.getMessage()); }
    }

    // ── Parser récursif — +,−,×,÷ routés via ServeurBasic ─────────────────
    private double parseExpr(String s,int[]p) throws Exception {
        if(!connB) throw new Exception("ServeurBasic requis pour les calculs");
        double r=parseTerm(s,p);
        while(p[0]<s.length()&&(s.charAt(p[0])=='+'||s.charAt(p[0])=='-')) {
            char op=s.charAt(p[0]++);
            double t=parseTerm(s,p);
            r=op=='+'?svcB.addD(r,t):svcB.subtractD(r,t);
        }
        return r;
    }
    private double parseTerm(String s,int[]p) throws Exception {
        if(!connB) throw new Exception("ServeurBasic requis pour les calculs");
        double r=parsePow(s,p);
        while(p[0]<s.length()&&(s.charAt(p[0])=='*'||s.charAt(p[0])=='/')) {
            char op=s.charAt(p[0]++);
            double t=parsePow(s,p);
            if(op=='/'&&Math.abs(t)<1e-300) throw new Exception("÷0");
            r=op=='*'?svcB.multiplyD(r,t):svcB.divideD(r,t);
        }
        return r;
    }
    private double parsePow(String s,int[]p)throws Exception{double b=parseUn(s,p);if(p[0]<s.length()&&s.charAt(p[0])=='^'){p[0]++;return applyFn("power",b,parsePow(s,p));}return b;}
    private double parseUn(String s,int[]p)throws Exception{if(p[0]<s.length()&&s.charAt(p[0])=='-'){p[0]++;return-parseFact(s,p);}if(p[0]<s.length()&&s.charAt(p[0])=='+')p[0]++;return parseFact(s,p);}
    private double parseFact(String s,int[]p)throws Exception{if(p[0]>=s.length())throw new Exception("Incomplet");if(s.charAt(p[0])=='('){p[0]++;double r=parseExpr(s,p);if(p[0]>=s.length()||s.charAt(p[0])!=')')throw new Exception("')' manquante");p[0]++;return r;}for(String fn:new String[]{"sinh","cosh","tanh","sqrt","log","sin","cos","tan","ln"}){if(s.startsWith(fn,p[0])){p[0]+=fn.length();if(p[0]>=s.length()||s.charAt(p[0])!='(')throw new Exception("'(' après "+fn);p[0]++;double arg=parseExpr(s,p);if(p[0]>=s.length()||s.charAt(p[0])!=')')throw new Exception("')' après "+fn);p[0]++;return applyFn(fn,arg,0);}}int st=p[0];while(p[0]<s.length()&&(Character.isDigit(s.charAt(p[0]))||s.charAt(p[0])=='.'))p[0]++;if(p[0]==st)throw new Exception("Symbole inattendu");return Double.parseDouble(s.substring(st,p[0]));}
    private double applyFn(String fn,double a,double b)throws Exception{if(!connB){noSrv("ServeurBasic");throw new Exception("ServeurBasic hors ligne");}switch(fn){case"sin":return svcB.sin(a);case"cos":return svcB.cos(a);case"tan":return svcB.tan(a);case"log":return svcB.log(a);case"ln":return svcB.ln(a);case"sqrt":return svcB.sqrt(a);case"sinh":return svcB.sinh(a);case"cosh":return svcB.cosh(a);case"tanh":return svcB.tanh(a);case"power":return svcB.power(a,b);default:throw new Exception("Fn inconnue: "+fn);}}
    @Override public void keyTyped(KeyEvent e){}@Override public void keyPressed(KeyEvent e){}
    @Override public void keyReleased(KeyEvent e){if(e.getKeyCode()==KeyEvent.VK_ENTER)evaluate();if(e.getKeyCode()==KeyEvent.VK_ESCAPE){tfExpr.setText("");tfDisplay.setText("0");}}

    // ══════════════════════════════════════════════════════════════════════
    //  TABs 1-5 — inchangés (matrices, systèmes, optim, conv, prog)
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buildMatTab(){JPanel root=tp(new BorderLayout(8,8));root.setBorder(new EmptyBorder(12,12,12,12));JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));top.setOpaque(false);JSpinner sR=sp2(2,1,6),sC=sp2(2,1,6);EmberButton gen=new EmberButton("⊞  Générer",BG4,AMBER,false);gen.addActionListener(e->{fillMat(panMatA,(int)sR.getValue(),(int)sC.getValue(),true);fillMat(panMatB,(int)sR.getValue(),(int)sC.getValue(),false);});top.add(lbl("Lignes :"));top.add(sR);top.add(lbl("Colonnes :"));top.add(sC);top.add(gen);root.add(top,BorderLayout.NORTH);JPanel mats=new JPanel(new GridLayout(1,2,10,0));mats.setOpaque(false);panMatA=card2("Matrice  A",AMBER);panMatB=card2("Matrice  B",GOLD);mats.add(panMatA);mats.add(panMatB);root.add(mats,BorderLayout.CENTER);JPanel btm=new JPanel(new BorderLayout(6,6));btm.setOpaque(false);JPanel br=new JPanel(new FlowLayout(FlowLayout.CENTER,10,5));br.setOpaque(false);String[][]ops={{"A + B","add"},{"A × B","mul"},{"det(A)","det"},{"Aᵀ","tr"}};Color[]oc={TEAL,ICE,LILAC,GOLD};for(int i=0;i<ops.length;i++){final String op=ops[i][1];int fi=i;EmberButton b=new EmberButton(ops[i][0],BG4,oc[fi],false);b.addActionListener(e->matOp(op));br.add(b);}taMatResult=ra(AMBER);btm.add(br,BorderLayout.NORTH);btm.add(sw(taMatResult),BorderLayout.CENTER);root.add(btm,BorderLayout.SOUTH);SwingUtilities.invokeLater(()->{fillMat(panMatA,2,2,true);fillMat(panMatB,2,2,false);});return root;}
    private void fillMat(JPanel p,int rows,int cols,boolean isA){p.removeAll();JPanel g=new JPanel(new GridLayout(rows,cols,4,4));g.setOpaque(false);JTextField[][]f=new JTextField[rows][cols];for(int i=0;i<rows;i++)for(int j=0;j<cols;j++){f[i][j]=mfld("0");g.add(f[i][j]);}if(isA)mA=f;else mB=f;p.add(g,BorderLayout.CENTER);p.revalidate();p.repaint();}
    private void matOp(String op){if(!connA){noSrv("ServeurAdvanced");return;}try{if(mA==null){taMatResult.setText("Générez d'abord.");return;}double[][]a=rm(mA),b=mB!=null?rm(mB):null;switch(op){case"add":taMatResult.setText(ms(svcA.addMatrix(a,b)));break;case"mul":taMatResult.setText(ms(svcA.multiplyMatrix(a,b)));break;case"det":taMatResult.setText("det(A) = "+String.format("%.10g",svcA.determinant(a)));break;case"tr":taMatResult.setText(ms(tr(a)));break;}}catch(Exception ex){taMatResult.setText("Erreur : "+ex.getMessage());}}
    private JPanel buildSysTab(){JPanel root=tp(new BorderLayout(8,8));root.setBorder(new EmptyBorder(12,12,12,12));JPanel info=ip("Résolution  Ax = b","LU + pivot partiel + raffinement  ·  jusqu'à 15×15",TEAL);JPanel ctrl=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));ctrl.setOpaque(false);JSpinner sN=sp2(3,2,15);EmberButton gen=new EmberButton("⊞  Générer",BG4,TEAL,false);gen.addActionListener(e->buildSysGrid((int)sN.getValue()));EmberButton ex=new EmberButton("Exemple 3×3",BG4,T2,false);ex.addActionListener(e->{sN.setValue(3);buildSysGrid(3);SwingUtilities.invokeLater(this::fillEx);});ctrl.add(lbl("Taille n :"));ctrl.add(sN);ctrl.add(gen);ctrl.add(ex);JPanel top=tp(new BorderLayout(0,6));top.add(info,BorderLayout.NORTH);top.add(ctrl,BorderLayout.SOUTH);root.add(top,BorderLayout.NORTH);JPanel mats=tp(new BorderLayout(6,0));panSysA=card2("Matrice  A",TEAL);panSysB=card2("Vecteur  b",GOLD);panSysB.setPreferredSize(new Dimension(120,0));mats.add(panSysA,BorderLayout.CENTER);mats.add(panSysB,BorderLayout.EAST);root.add(mats,BorderLayout.CENTER);JPanel btm=tp(new BorderLayout(6,6));JPanel br=new JPanel(new FlowLayout(FlowLayout.CENTER,12,5));br.setOpaque(false);EmberButton sv=new EmberButton("▶  Résoudre  Ax = b",new Color(5,35,28),TEAL,true);sv.setFont(new Font("Segoe UI Emoji",Font.BOLD,14));sv.addActionListener(e->solveSystem());EmberButton cl=new EmberButton("Effacer",BC,LAVA,false);cl.addActionListener(e->clrSys());EmberButton cp=new EmberButton("⎘ Copier",BG4,T2,false);cp.addActionListener(e->clip(taSysResult.getText()));br.add(sv);br.add(cl);br.add(cp);taSysResult=ra(TEAL);btm.add(br,BorderLayout.NORTH);btm.add(sw(taSysResult),BorderLayout.CENTER);root.add(btm,BorderLayout.SOUTH);SwingUtilities.invokeLater(()->buildSysGrid(3));return root;}
    private void buildSysGrid(int n){panSysA.removeAll();panSysB.removeAll();JPanel gA=new JPanel(new GridLayout(n,n,4,4));gA.setOpaque(false);JPanel gB=new JPanel(new GridLayout(n,1,4,4));gB.setOpaque(false);sysAFields=new JTextField[n][n];sysBFields=new JTextField[n];for(int i=0;i<n;i++){for(int j=0;j<n;j++){sysAFields[i][j]=mfld("0");gA.add(sysAFields[i][j]);}sysBFields[i]=mfld("0");sysBFields[i].setForeground(GOLD);gB.add(sysBFields[i]);}panSysA.add(gA,BorderLayout.CENTER);panSysB.add(gB,BorderLayout.CENTER);panSysA.revalidate();panSysA.repaint();panSysB.revalidate();panSysB.repaint();taSysResult.setText("Système "+n+"×"+n+" généré.");}
    private void fillEx(){double[][]A={{2,1,-1},{-3,-1,2},{-2,1,2}};double[]b={8,-11,-3};for(int i=0;i<3;i++){for(int j=0;j<3;j++)sysAFields[i][j].setText(String.valueOf((int)A[i][j]));sysBFields[i].setText(String.valueOf((int)b[i]));}taSysResult.setText("Exemple 3×3 chargé.");}
    private void clrSys(){if(sysAFields!=null){for(JTextField[]r:sysAFields)for(JTextField f:r)f.setText("0");for(JTextField f:sysBFields)f.setText("0");}taSysResult.setText("Effacé.");}
    private void solveSystem(){if(!connA){noSrv("ServeurAdvanced");return;}if(sysAFields==null){taSysResult.setText("Générez d'abord.");return;}int n=sysAFields.length;taSysResult.setForeground(T3);taSysResult.setText("⏳ LU…");SwingWorker<double[],Void>w=new SwingWorker<double[],Void>(){final double[][]A=new double[n][n];final double[]b=new double[n];@Override protected double[]doInBackground()throws Exception{for(int i=0;i<n;i++){for(int j=0;j<n;j++)A[i][j]=Double.parseDouble(sysAFields[i][j].getText().trim());b[i]=Double.parseDouble(sysBFields[i].getText().trim());}return svcA.solveLinearSystem(A,b);}@Override protected void done(){try{showSysSol(get(),A,b,n);}catch(java.util.concurrent.ExecutionException ex){taSysResult.setForeground(LAVA);taSysResult.setText("❌  "+ex.getCause().getMessage());}catch(Exception ex){taSysResult.setForeground(LAVA);taSysResult.setText("❌  "+ex.getMessage());}}};w.execute();}
    private void showSysSol(double[]res,double[][]A,double[]b,int n){double cond=res[n],mr=res[n+1];String ct=cond<1e4?"EXCELLENT":cond<1e10?"MODÉRÉ":"DÉGRADÉ",rt=mr<1e-10?"MACHINE":mr<1e-6?"EXCELLENT":"RÉDUIT";int W=60;StringBuilder sb=new StringBuilder();sb.append(bx("SOLUTION  Ax = b","LU Pivot + Raffinement",W));sb.append(mb(new String[][]{{"Taille",n+"×"+n},{"Cond(A)",String.format("%.3e  [%s]",cond,ct)},{"Résidu",String.format("%.3e  [%s]",mr,rt)}},W));sb.append(sh("  Vecteur solution  x*",W));for(int i=0;i<n;i++)sb.append(String.format("   x%-3s  =  %+.14g%n",sb2(i+1),res[i]));sb.append(sh("  Vérification",W));for(int i=0;i<n;i++){double ax=0;for(int j=0;j<n;j++)ax+=A[i][j]*res[j];double ri=ax-b[i];sb.append(String.format("   x%-5s  %+14.6g  b=%+14.6g  r=%+10.2e  %s%n",sb2(i+1),ax,b[i],ri,Math.abs(ri)<1e-6?"✔":"⚠"));}sb.append("─".repeat(W)+"\n");taSysResult.setForeground(cond>1e10?GOLD:mr<1e-6?TEAL:GOLD);taSysResult.setText(sb.toString());taSysResult.setCaretPosition(0);}
    private JPanel buildOptTab(){JPanel root=tp(new BorderLayout(8,8));root.setBorder(new EmptyBorder(12,12,12,12));JPanel info=ip("Optimisation Linéaire  min/max  Z = cᵀx","Simplexe Big-M  (LP)  ·  Branch & Bound  (ILP)",LILAC);JPanel ctrl=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));ctrl.setOpaque(false);JSpinner sV=sp2(2,1,10),sC=sp2(2,1,20);EmberButton gen=new EmberButton("⊞  Générer",BS,LILAC,false);gen.addActionListener(e->{optNV=(int)sV.getValue();optNC=(int)sC.getValue();buildOptGrid(optNV,optNC);});EmberButton ex=new EmberButton("Exemple",BG4,T2,false);ex.addActionListener(e->{sV.setValue(2);sC.setValue(3);optNV=2;optNC=3;buildOptGrid(2,3);SwingUtilities.invokeLater(this::fillOptEx);});ButtonGroup bg2=new ButtonGroup();optMax=new JRadioButton("Max");optMax.setSelected(true);optMin=new JRadioButton("Min");for(JRadioButton rr:new JRadioButton[]{optMax,optMin}){rr.setOpaque(false);rr.setFont(FFD);bg2.add(rr);}optMax.setForeground(TEAL);optMin.setForeground(GOLD);optInt=new JCheckBox("  ⚡ Entière (ILP)");optInt.setOpaque(false);optInt.setForeground(LILAC);optInt.setFont(FLB2);ctrl.add(lbl("Vars :"));ctrl.add(sV);ctrl.add(lbl("Cstrs :"));ctrl.add(sC);ctrl.add(gen);ctrl.add(ex);ctrl.add(Box.createHorizontalStrut(8));ctrl.add(optMax);ctrl.add(optMin);ctrl.add(Box.createHorizontalStrut(8));ctrl.add(optInt);JPanel top=tp(new BorderLayout(0,6));top.add(info,BorderLayout.NORTH);top.add(ctrl,BorderLayout.SOUTH);root.add(top,BorderLayout.NORTH);panOptGrid=new JPanel();panOptGrid.setBackground(BG2);JScrollPane sc=new JScrollPane(panOptGrid);sc.getViewport().setBackground(BG2);sc.setBorder(BorderFactory.createLineBorder(new Color(255,180,0,28),1,true));root.add(sc,BorderLayout.CENTER);JPanel btm=tp(new BorderLayout(6,6));JPanel br=new JPanel(new FlowLayout(FlowLayout.CENTER,12,5));br.setOpaque(false);EmberButton sv=new EmberButton("▶  Résoudre",BS,LILAC,true);sv.setFont(new Font("Segoe UI Emoji",Font.BOLD,14));sv.addActionListener(e->solveOpt());EmberButton cl=new EmberButton("Effacer",BC,LAVA,false);cl.addActionListener(e->clrOpt());EmberButton cp=new EmberButton("⎘ Copier",BG4,T2,false);cp.addActionListener(e->clip(taOpt.getText()));br.add(sv);br.add(cl);br.add(cp);taOpt=ra(LILAC);btm.add(br,BorderLayout.NORTH);btm.add(sw(taOpt),BorderLayout.CENTER);root.add(btm,BorderLayout.SOUTH);SwingUtilities.invokeLater(()->buildOptGrid(2,2));return root;}
    @SuppressWarnings({"unchecked","rawtypes"})
    private void buildOptGrid(int nV,int nC){panOptGrid.removeAll();panOptGrid.setLayout(new GridBagLayout());panOptGrid.setBorder(new EmptyBorder(12,16,12,16));optObj=new JTextField[nV];optCon=new JTextField[nC][nV];optOps=new JComboBox[nC];optRhs=new JTextField[nC];GridBagConstraints gc=new GridBagConstraints();gc.fill=GridBagConstraints.HORIZONTAL;gc.ipady=7;gc.insets=new Insets(4,4,4,4);gc.gridy=0;gc.gridx=0;gc.weightx=0.18;panOptGrid.add(ch("",T3),gc);for(int j=0;j<nV;j++){gc.gridx=j+1;gc.weightx=1.0;panOptGrid.add(ch("x"+sb2(j+1),ICE),gc);}gc.gridx=nV+1;gc.weightx=0.3;panOptGrid.add(ch("op",T3),gc);gc.gridx=nV+2;gc.weightx=1.0;panOptGrid.add(ch("b",GOLD),gc);gc.gridy=1;gc.gridx=0;gc.weightx=0.18;JLabel zl=new JLabel("Z =",SwingConstants.RIGHT);zl.setFont(new Font("Segoe UI Emoji",Font.BOLD,17));zl.setForeground(TEAL);panOptGrid.add(zl,gc);for(int j=0;j<nV;j++){gc.gridx=j+1;gc.weightx=1.0;optObj[j]=of2("1");optObj[j].setForeground(TEAL);panOptGrid.add(optObj[j],gc);}gc.gridx=nV+1;panOptGrid.add(new JLabel(""),gc);gc.gridx=nV+2;panOptGrid.add(new JLabel(""),gc);gc.gridy=2;gc.gridx=0;gc.gridwidth=nV+3;gc.ipady=0;JSeparator sep=new JSeparator();sep.setForeground(new Color(255,180,0,30));panOptGrid.add(sep,gc);gc.gridwidth=1;gc.ipady=7;for(int i=0;i<nC;i++){gc.gridy=3+i;gc.gridx=0;gc.weightx=0.18;JLabel cl=new JLabel("C"+sb2(i+1)+" :",SwingConstants.RIGHT);cl.setFont(FLB2);cl.setForeground(T3);panOptGrid.add(cl,gc);for(int j=0;j<nV;j++){gc.gridx=j+1;gc.weightx=1.0;optCon[i][j]=of2("0");panOptGrid.add(optCon[i][j],gc);}gc.gridx=nV+1;gc.weightx=0.3;JComboBox<String>cb=new JComboBox<>(new String[]{"≤","≥","="});cb.setBackground(BG3);cb.setForeground(Color.WHITE);cb.setFont(new Font("Segoe UI Symbol",Font.BOLD,17));cb.setRenderer(new javax.swing.plaf.basic.BasicComboBoxRenderer(){@Override public java.awt.Component getListCellRendererComponent(javax.swing.JList list,Object value,int index,boolean isSelected,boolean hasFocus){super.getListCellRendererComponent(list,value,index,isSelected,hasFocus);setFont(new Font("Segoe UI Symbol",Font.BOLD,17));if(isSelected){setBackground(AMBER);setForeground(Color.WHITE);}else{setBackground(BG3);setForeground(LILAC);}return this;}});optOps[i]=cb;panOptGrid.add(cb,gc);gc.gridx=nV+2;gc.weightx=1.0;optRhs[i]=of2("0");optRhs[i].setForeground(GOLD);panOptGrid.add(optRhs[i],gc);}gc.gridy=3+nC;gc.gridx=0;gc.gridwidth=nV+3;gc.insets=new Insets(10,4,4,4);JLabel note=new JLabel("  ℹ  x₁,…,x"+sb2(nV)+" ≥ 0  (implicite)");note.setFont(FLB);note.setForeground(T3);panOptGrid.add(note,gc);panOptGrid.revalidate();panOptGrid.repaint();taOpt.setText("LP "+nC+"×"+nV+" généré.");}
    private void fillOptEx(){if(optObj==null||optObj.length<2)return;optObj[0].setText("5");optObj[1].setText("4");double[][]ax={{6,4},{1,2},{1,-1}};double[]bx={24,6,4};for(int i=0;i<Math.min(3,optCon.length);i++){for(int j=0;j<2;j++)optCon[i][j].setText(String.valueOf((int)ax[i][j]));optRhs[i].setText(String.valueOf((int)bx[i]));optOps[i].setSelectedIndex(0);}optMax.setSelected(true);}
    private void clrOpt(){if(optObj!=null)for(JTextField f:optObj)f.setText("0");if(optCon!=null)for(JTextField[]r:optCon)for(JTextField f:r)f.setText("0");if(optRhs!=null)for(JTextField f:optRhs)f.setText("0");taOpt.setText("Effacé.");}
    private void solveOpt(){if(!connA){noSrv("ServeurAdvanced");return;}if(optObj==null){taOpt.setText("Générez d'abord.");return;}final int nV=optObj.length,nC=optRhs.length;final boolean max=optMax.isSelected(),ist=optInt.isSelected();taOpt.setForeground(T3);taOpt.setText("⏳ Calcul…");SwingWorker<double[],Void>w=new SwingWorker<double[],Void>(){final double[]c=new double[nV];final double[][]A=new double[nC][nV];final double[]b=new double[nC];final String[]op2=new String[nC];@Override protected double[]doInBackground()throws Exception{for(int j=0;j<nV;j++)c[j]=Double.parseDouble(optObj[j].getText().trim());for(int i=0;i<nC;i++){for(int j=0;j<nV;j++)A[i][j]=Double.parseDouble(optCon[i][j].getText().trim());b[i]=Double.parseDouble(optRhs[i].getText().trim());String sl=(String)optOps[i].getSelectedItem();op2[i]="≤".equals(sl)?"<=":"≥".equals(sl)?">=":"=";}return svcA.solveLinearProgram(c,A,b,op2,max,ist);}@Override protected void done(){try{showOptSol(get(),c,A,b,op2,nV,nC,max,ist);}catch(java.util.concurrent.ExecutionException ex){taOpt.setForeground(LAVA);taOpt.setText("❌  "+ex.getCause().getMessage());}catch(Exception ex){taOpt.setForeground(LAVA);taOpt.setText("❌  "+ex.getMessage());}}};w.execute();}
    private void showOptSol(double[]res,double[]c,double[][]A,double[]b,String[]ops,int n,int m,boolean max,boolean ist){double z=res[n];int st=(int)res[n+1],it=(int)res[n+2];int W=62;StringBuilder sb=new StringBuilder();sb.append(bx("OPTIMISATION  "+(max?"MAX":"MIN"),st==1?"ILP B&B ("+it+" nœuds)":"LP Simplexe ("+it+" itér.)",W));sb.append(mb(new String[][]{{"Taille",m+" cstrs × "+n+" vars"},{"Algo",st==1?"Branch & Bound":"Simplexe Big-M"},{"Type",st==1?"Entière":"Continue"}},W));StringBuilder fo=new StringBuilder("   Z = ");for(int j=0;j<n;j++){if(j>0)fo.append(c[j]>=0?" + ":" − ");else if(c[j]<0)fo.append("−");fo.append(String.format("%.4g·x%s",Math.abs(c[j]),sb2(j+1)));}sb.append(fo).append("\n\n");sb.append(sh("  Variables optimales",W));double mv=mav(res,n);for(int j=0;j<n;j++){double v=ist?Math.round(res[j]):res[j];sb.append(String.format("   x%-3s  =  %-18s  %s%n",sb2(j+1),fo2(v,ist),bar(v,mv,20)));}sb.append("\n   "+"━".repeat(W-4)+"\n"+String.format("   Z*  =  %-20s  (%s)%n",fo2(z,ist),max?"max":"min")+"   "+"━".repeat(W-4)+"\n\n");sb.append(sh("  Vérification contraintes",W));for(int i=0;i<m;i++){double lhs=0;for(int j=0;j<n;j++)lhs+=A[i][j]*(ist?Math.round(res[j]):res[j]);String os="<=".equals(ops[i])?"≤":">=".equals(ops[i])?"≥":"=";boolean sat="<=".equals(ops[i])?lhs<=b[i]+1e-5:">=".equals(ops[i])?lhs>=b[i]-1e-5:Math.abs(lhs-b[i])<1e-5;double sl2="<=".equals(ops[i])?b[i]-lhs:lhs-b[i];sb.append(String.format("   C%-3s  %+15.5g  %3s  %+13.5g  %s%n",sb2(i+1),lhs,os,b[i],sat?"✔ (écart "+String.format("%+.3g",sl2)+")":"✗ VIOLÉE"));}sb.append("─".repeat(W)+"\n");taOpt.setForeground(LILAC);taOpt.setText(sb.toString());taOpt.setCaretPosition(0);}
    private JPanel buildConvTab(){JPanel root=tp(new BorderLayout(10,10));root.setBorder(new EmptyBorder(24,80,24,80));String[][]cats={{"Température","Celsius|Fahrenheit|Kelvin"},{"Distance","Mètre|Kilomètre|Mile|Pied|Pouce|Centimètre"},{"Masse","Kilogramme|Livre|Tonne|Once|Gramme"},{"Volume","Litre|Gallon US|Millilitre|Centilitre|Mètre³"},{"Temps","Seconde|Minute|Heure|Jour|Semaine"},{"Vitesse","m/s|km/h|mph|nœud"},{"Pression","Pascal|Bar|Atmosphère|PSI"},{"Énergie","Joule|Calorie|kWh|eV"}};String[]cn=new String[cats.length];for(int i=0;i<cats.length;i++)cn[i]=cats[i][0];JComboBox<String>cbCat=cb2(cn),cbF=cb2(new String[0]),cbT=cb2(new String[0]);Runnable fill=()->{int idx=cbCat.getSelectedIndex();String[]u=cats[idx][1].split("\\|");cbF.removeAllItems();cbT.removeAllItems();for(String uu:u){cbF.addItem(uu);cbT.addItem(uu);}if(u.length>1)cbT.setSelectedIndex(1);};fill.run();cbCat.addActionListener(e->fill.run());cbCat.setRenderer(new javax.swing.plaf.basic.BasicComboBoxRenderer(){@Override public java.awt.Component getListCellRendererComponent(javax.swing.JList list,Object value,int index,boolean isSelected,boolean hasFocus){super.getListCellRendererComponent(list,value,index,isSelected,hasFocus);if(isSelected){setBackground(AMBER);setForeground(Color.WHITE);}else{setBackground(BG3);setForeground(T1);}return this;}});cbF.setRenderer(new javax.swing.plaf.basic.BasicComboBoxRenderer(){@Override public java.awt.Component getListCellRendererComponent(javax.swing.JList list,Object value,int index,boolean isSelected,boolean hasFocus){super.getListCellRendererComponent(list,value,index,isSelected,hasFocus);if(isSelected){setBackground(AMBER);setForeground(Color.WHITE);}else{setBackground(BG3);setForeground(T1);}return this;}});cbT.setRenderer(new javax.swing.plaf.basic.BasicComboBoxRenderer(){@Override public java.awt.Component getListCellRendererComponent(javax.swing.JList list,Object value,int index,boolean isSelected,boolean hasFocus){super.getListCellRendererComponent(list,value,index,isSelected,hasFocus);if(isSelected){setBackground(AMBER);setForeground(Color.WHITE);}else{setBackground(BG3);setForeground(T1);}return this;}});JTextField tfIn=fld(FFD),tfOut=fld(FFD);tfOut.setEditable(false);tfOut.setForeground(TEAL);EmberButton btn=new EmberButton("▶  Convertir",BV,TEAL,true);btn.setFont(new Font("Segoe UI Emoji",Font.BOLD,14));btn.addActionListener(e->{try{double v=Double.parseDouble(tfIn.getText().trim());tfOut.setText(String.format("%.10g",conv2(v,(String)cbF.getSelectedItem(),(String)cbT.getSelectedItem())));}catch(Exception ex){tfOut.setText("Erreur");}});ForgeCard form=new ForgeCard();form.setLayout(new GridBagLayout());form.setBorder(new EmptyBorder(28,36,28,36));GridBagConstraints gc=new GridBagConstraints();gc.fill=GridBagConstraints.HORIZONTAL;gc.insets=new Insets(10,8,10,8);fr(form,gc,0,"Catégorie :",cbCat);fr(form,gc,1,"De :",cbF);fr(form,gc,2,"Valeur :",tfIn);fr(form,gc,3,"Vers :",cbT);fr(form,gc,4,"Résultat :",tfOut);gc.gridx=0;gc.gridy=5;gc.gridwidth=2;gc.insets=new Insets(18,8,8,8);form.add(btn,gc);JPanel ctr=new JPanel(new FlowLayout(FlowLayout.CENTER));ctr.setOpaque(false);ctr.add(form);root.add(ctr,BorderLayout.CENTER);return root;}
    private void fr(JPanel p,GridBagConstraints gc,int row,String label,JComponent fld){gc.gridx=0;gc.gridy=row;gc.gridwidth=1;gc.weightx=0.35;JLabel l=new JLabel(label);l.setFont(FLB2);l.setForeground(T2);p.add(l,gc);gc.gridx=1;gc.weightx=0.65;p.add(fld,gc);}
    private double conv2(double v,String from,String to){return fromSI(toSI(v,from),to);}
    private double toSI(double v,String u){switch(u){case"Celsius":return v;case"Fahrenheit":return(v-32)*5.0/9;case"Kelvin":return v-273.15;case"Mètre":return v;case"Kilomètre":return v*1000;case"Mile":return v*1609.344;case"Pied":return v*0.3048;case"Pouce":return v*0.0254;case"Centimètre":return v/100;case"Kilogramme":return v;case"Livre":return v*0.453592;case"Tonne":return v*1000;case"Once":return v*0.0283495;case"Gramme":return v/1000;case"Litre":return v;case"Gallon US":return v*3.78541;case"Millilitre":return v/1000;case"Centilitre":return v/100;case"Mètre³":return v*1000;case"Seconde":return v;case"Minute":return v*60;case"Heure":return v*3600;case"Jour":return v*86400;case"Semaine":return v*604800;case"m/s":return v;case"km/h":return v/3.6;case"mph":return v*0.44704;case"nœud":return v*0.514444;case"Pascal":return v;case"Bar":return v*1e5;case"Atmosphère":return v*101325;case"PSI":return v*6894.76;case"Joule":return v;case"Calorie":return v*4.184;case"kWh":return v*3.6e6;case"eV":return v*1.602e-19;default:return v;}}
    private double fromSI(double v,String u){switch(u){case"Celsius":return v;case"Fahrenheit":return v*9.0/5+32;case"Kelvin":return v+273.15;case"Mètre":return v;case"Kilomètre":return v/1000;case"Mile":return v/1609.344;case"Pied":return v/0.3048;case"Pouce":return v/0.0254;case"Centimètre":return v*100;case"Kilogramme":return v;case"Livre":return v/0.453592;case"Tonne":return v/1000;case"Once":return v/0.0283495;case"Gramme":return v*1000;case"Litre":return v;case"Gallon US":return v/3.78541;case"Millilitre":return v*1000;case"Centilitre":return v*100;case"Mètre³":return v/1000;case"Seconde":return v;case"Minute":return v/60;case"Heure":return v/3600;case"Jour":return v/86400;case"Semaine":return v/604800;case"m/s":return v;case"km/h":return v*3.6;case"mph":return v/0.44704;case"nœud":return v/0.514444;case"Pascal":return v;case"Bar":return v/1e5;case"Atmosphère":return v/101325;case"PSI":return v/6894.76;case"Joule":return v;case"Calorie":return v/4.184;case"kWh":return v/3.6e6;case"eV":return v/1.602e-19;default:return v;}}
    private JPanel buildProgTab(){JPanel root=tp(new BorderLayout(8,8));root.setBorder(new EmptyBorder(12,12,12,12));JPanel vr=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));vr.setOpaque(false);JTextField tn=fld(FFD),tv=fld(FFD);tn.setPreferredSize(new Dimension(110,32));tv.setPreferredSize(new Dimension(130,32));EmberButton sBtn=new EmberButton("Définir",new Color(8,40,20),TEAL,false);EmberButton cBtn=new EmberButton("Effacer tout",BC,LAVA,false);sBtn.addActionListener(e->{try{String nm=tn.getText().trim();if(!nm.matches("[a-zA-Z_][a-zA-Z0-9_]*"))throw new Exception("Nom invalide");vars.put(nm,Double.parseDouble(tv.getText().trim()));refVars();tn.setText("");tv.setText("");}catch(Exception ex){JOptionPane.showMessageDialog(root,"Erreur : "+ex.getMessage());}});cBtn.addActionListener(e->{vars.clear();refVars();});vr.add(lbl("Variable :"));vr.add(tn);vr.add(lbl("Valeur :"));vr.add(tv);vr.add(sBtn);vr.add(cBtn);taVarList=ra(TEAL);taVarList.setRows(3);JPanel top=tp(new BorderLayout(4,4));top.add(vr,BorderLayout.NORTH);top.add(sw(taVarList),BorderLayout.CENTER);root.add(top,BorderLayout.NORTH);Font mf;try{mf=FMN.canDisplay('a')?FMN:FMN2;}catch(Exception e){mf=FMN2;}JPanel mid=tp(new BorderLayout(4,4));mid.add(lbl("Expression  (ex. : a * sin(b) + sqrt(c^2 + 4))"),BorderLayout.NORTH);taProgram=new JTextArea(8,50);taProgram.setFont(mf);taProgram.setBackground(BG3);taProgram.setForeground(ICE);taProgram.setCaretColor(AMBER);taProgram.setBorder(new EmptyBorder(12,14,12,14));mid.add(sw(taProgram),BorderLayout.CENTER);root.add(mid,BorderLayout.CENTER);JPanel btm=new JPanel(new FlowLayout(FlowLayout.CENTER,10,8));btm.setOpaque(false);EmberButton calc=new EmberButton("▶  Calculer",new Color(8,40,20),TEAL,true);calc.setFont(new Font("Segoe UI Emoji",Font.BOLD,14));calc.addActionListener(e->calcProg());btm.add(calc);root.add(btm,BorderLayout.SOUTH);return root;}
    private void refVars(){StringBuilder sb=new StringBuilder();vars.forEach((k,v)->sb.append(k).append(" = ").append(v).append("\n"));taVarList.setText(sb.length()>0?sb.toString():"(aucune variable définie)");}
    private void calcProg(){try{String expr=taProgram.getText().trim();if(expr.isEmpty())return;List<Map.Entry<String,Double>>sorted=new ArrayList<>(vars.entrySet());sorted.sort((a,b)->b.getKey().length()-a.getKey().length());for(Map.Entry<String,Double>en:sorted)expr=expr.replaceAll("\\b"+en.getKey()+"\\b",en.getValue().toString());double r=parseExpr(expr.replaceAll("\\s+",""),new int[]{0});JOptionPane.showMessageDialog(this,"<html><b>Résultat</b>  =  "+String.format("%.14g",r)+"</html>","Programmation",JOptionPane.INFORMATION_MESSAGE);}catch(Exception ex){JOptionPane.showMessageDialog(this,"Erreur : "+ex.getMessage());}}

    // ══════════════════════════════════════════════════════════════════════
    //  TAB 6 — GRAPHEUR  (asymptotes + tangente améliorée)
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buildGraphTab() {
        JPanel root=tp(new BorderLayout(8,8)); root.setBorder(new EmptyBorder(10,10,10,10));

        // ── Control bar ────────────────────────────────────────────────────
        ForgeCard ctrl=new ForgeCard(); ctrl.setLayout(new FlowLayout(FlowLayout.LEFT,9,8)); ctrl.setBorder(new EmptyBorder(6,12,6,12));
        tfFunc=fld(FEX); tfFunc.setPreferredSize(new Dimension(230,32)); tfFunc.addActionListener(e->analyzeFunc());
        tfGXMin=fld(FFD); tfGXMin.setPreferredSize(new Dimension(62,32)); tfGXMin.setText("-10");
        tfGXMax=fld(FFD); tfGXMax.setPreferredSize(new Dimension(62,32)); tfGXMax.setText("10");
        spGPts=sp2(600,50,2000);
        cbD1=new JCheckBox("f'(x)"); cbD1.setOpaque(false); cbD1.setForeground(MINT);  cbD1.setFont(FLB2);
        cbD2=new JCheckBox("f''(x)"); cbD2.setOpaque(false); cbD2.setForeground(LILAC); cbD2.setFont(FLB2);
        EmberButton btnAna=new EmberButton("▶  Analyser",BE,TEAL,true);
        btnAna.setFont(new Font("Segoe UI Emoji",Font.BOLD,14)); btnAna.addActionListener(e->analyzeFunc());
        EmberButton btnClr=new EmberButton("Réinit.",BC,ROSE,false);
        btnClr.setFont(new Font("Segoe UI Emoji",Font.PLAIN,14));
        btnClr.addActionListener(e->{graphCanvas.reset();taGraphRes.setText("Saisissez f(x) puis ▶ Analyser");lblGraphStatus.setText("  Saisissez f(x) ci-dessus");});
        ctrl.add(lbl("f(x) =")); ctrl.add(tfFunc);
        ctrl.add(lbl("  x ∈ [")); ctrl.add(tfGXMin); ctrl.add(lbl(",")); ctrl.add(tfGXMax); ctrl.add(lbl("]"));
        ctrl.add(lbl("  pts :")); ctrl.add(spGPts);
        ctrl.add(cbD1); ctrl.add(cbD2); ctrl.add(btnAna); ctrl.add(btnClr);
        root.add(ctrl,BorderLayout.NORTH);

        // ── Center: graph | results ────────────────────────────────────────
        JPanel center=tp(new BorderLayout(8,0));
        graphCanvas=new GraphCanvas(cbD1,cbD2);

        JPanel rp=tp(new BorderLayout(0,6)); rp.setPreferredSize(new Dimension(245,0));
        taGraphRes=ra(TEAL); taGraphRes.setText("Saisissez f(x) puis ▶ Analyser");
        EmberButton cpBtn=new EmberButton("⎘ Copier",BG4,T2,false); cpBtn.addActionListener(e->clip(taGraphRes.getText()));
        JPanel rpTop=ip("Analyse","Zéros · Extrema · Asymptotes · Intégrale",AMBER);
        JPanel rpBot=new JPanel(new FlowLayout(FlowLayout.LEFT)); rpBot.setOpaque(false); rpBot.add(cpBtn);
        rp.add(rpTop,BorderLayout.NORTH); rp.add(sw(taGraphRes),BorderLayout.CENTER); rp.add(rpBot,BorderLayout.SOUTH);
        center.add(graphCanvas,BorderLayout.CENTER); center.add(rp,BorderLayout.EAST);
        root.add(center,BorderLayout.CENTER);

        lblGraphStatus=new JLabel("  Saisissez f(x) ci-dessus, puis ▶ Analyser");
        lblGraphStatus.setFont(FLB); lblGraphStatus.setForeground(T3); lblGraphStatus.setBorder(new EmptyBorder(4,6,4,6));
        graphCanvas.statusLabel=lblGraphStatus;
        root.add(lblGraphStatus,BorderLayout.SOUTH);
        return root;
    }

    private void analyzeFunc() {
        if(!connA){noSrv("ServeurAdvanced");return;}
        String expr=tfFunc.getText().trim();
        if(expr.isEmpty()){taGraphRes.setText("❌  Saisissez une expression.");return;}
        double xMin,xMax;
        try{xMin=Double.parseDouble(tfGXMin.getText().trim());xMax=Double.parseDouble(tfGXMax.getText().trim());if(xMin>=xMax)throw new NumberFormatException();}
        catch(NumberFormatException ex){taGraphRes.setText("❌  Intervalle [xMin,xMax] invalide.");return;}
        final double fxMin=xMin,fxMax=xMax; final int pts=(int)spGPts.getValue();
        final boolean showD1=cbD1.isSelected(),showD2=cbD2.isSelected();
        taGraphRes.setForeground(T3); taGraphRes.setText("⏳  Analyse en cours…");

        SwingWorker<Void,String>w=new SwingWorker<Void,String>(){
            double[]yv,d1v=null,d2v=null,zeros,vAsym,hAsym; double[][]extrema; double integ;
            @Override protected Void doInBackground()throws Exception{
                publish("⏳  Évaluation f(x) sur "+pts+" points…");
                yv=svcA.evalFunction(expr,fxMin,fxMax,pts);
                if(showD1){publish("⏳  Calcul f'(x) …"); d1v=svcA.evalDerivativeArray(expr,fxMin,fxMax,pts,1);}
                if(showD2){publish("⏳  Calcul f''(x)…"); d2v=svcA.evalDerivativeArray(expr,fxMin,fxMax,pts,2);}
                publish("⏳  Recherche des zéros…");     zeros=svcA.findZeros(expr,fxMin,fxMax);
                publish("⏳  Localisation des extrema…"); extrema=svcA.findExtrema(expr,fxMin,fxMax);
                publish("⏳  Intégrale de Simpson…");     integ=svcA.integrate(expr,fxMin,fxMax,1000);
                publish("⏳  Asymptotes verticales…");    vAsym=svcA.findVerticalAsymptotes(expr,fxMin,fxMax);
                publish("⏳  Asymptotes horizontales…");  hAsym=svcA.findHorizontalAsymptotes(expr,fxMin,fxMax);
                return null;
            }
            @Override protected void process(List<String>chunks){taGraphRes.setForeground(T3);taGraphRes.setText(chunks.get(chunks.size()-1));}
            @Override protected void done(){
                try{get();graphCanvas.setData(expr,fxMin,fxMax,yv,zeros,extrema,d1v,d2v,vAsym,hAsym);showGraphResults(expr,fxMin,fxMax,zeros,extrema,integ,vAsym,hAsym);}
                catch(java.util.concurrent.ExecutionException ex){taGraphRes.setForeground(ROSE);taGraphRes.setText("❌  "+ex.getCause().getMessage());}
                catch(Exception ex){taGraphRes.setForeground(ROSE);taGraphRes.setText("❌  "+ex.getMessage());}
            }
        };
        w.execute();
    }

    private void showGraphResults(String expr,double xMin,double xMax,double[]zeros,double[][]extrema,double integ,double[]vAsym,double[]hAsym){
        int W=34; StringBuilder sb=new StringBuilder();
        sb.append("f(x) = ").append(expr).append("\n");
        sb.append("x ∈ [").append(xMin).append(", ").append(xMax).append("]\n");
        sb.append("─".repeat(W)).append("\n\n");
        // Zéros
        sb.append("◉ ZÉROS  f(x) = 0\n");
        if(zeros.length==0)sb.append("  Aucun zéro détecté\n");
        else for(double z:zeros)sb.append(String.format("  x = %+.8g%n",z));
        // Extrema
        sb.append("\n◈ EXTREMA  f'(x) = 0\n");
        if(extrema.length==0)sb.append("  Aucun extremum\n");
        else for(double[]ex:extrema){String t=ex[2]>0?"▲ Max":"▼ Min";sb.append(String.format("  %s  x = %+.5g%n     f(x) = %+.5g%n",t,ex[0],ex[1]));}
        // Asymptotes verticales
        sb.append("\n⊘ ASYMPTOTES VERTICALES\n");
        if(vAsym==null||vAsym.length==0)sb.append("  Aucune détectée\n");
        else for(double xa:vAsym)sb.append(String.format("  x = %+.6g  ┊┊┊%n",xa));
        // Asymptotes horizontales
        sb.append("\n─ ASYMPTOTES HORIZONTALES\n");
        if(hAsym==null||hAsym.length==0)sb.append("  Aucune détectée\n");
        else for(double ya:hAsym)sb.append(String.format("  y = %+.6g  ───%n",ya));
        // Intégrale
        sb.append("\n∫ INTÉGRALE  (Simpson×1000)\n");
        sb.append(String.format("  ∫ f dx = %+.10g%n",integ));
        // Tangente info
        sb.append("\n─".repeat(W/2)).append("\n");
        sb.append("💡 Cliquez sur le graphe\n   pour tracer la tangente.\n");
        taGraphRes.setForeground(TEAL); taGraphRes.setText(sb.toString()); taGraphRes.setCaretPosition(0);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  WIDGET FACTORY
    // ══════════════════════════════════════════════════════════════════════
    private JTextField fld(Font f){JTextField tf=new JTextField();tf.setBackground(BG3);tf.setForeground(T1);tf.setCaretColor(AMBER);tf.setFont(f);tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(255,180,0,38),1,true),new EmptyBorder(6,10,6,10)));return tf;}
    private JTextField mfld(String d){JTextField f=new JTextField(d);f.setBackground(BG3);f.setForeground(T1);f.setCaretColor(AMBER);f.setFont(new Font("Segoe UI Emoji",Font.BOLD,14));f.setHorizontalAlignment(JTextField.CENTER);f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(255,180,0,32),1),new EmptyBorder(3,3,3,3)));f.addFocusListener(new FocusAdapter(){@Override public void focusGained(FocusEvent e){f.selectAll();}});return f;}
    private JTextField of2(String d){JTextField f=mfld(d);f.setFont(new Font("Segoe UI Emoji",Font.BOLD,15));return f;}
    private <T>JComboBox<T>cb2(T[]items){JComboBox<T>cb=new JComboBox<>(items);cb.setBackground(BG3);cb.setForeground(Color.WHITE);cb.setFont(FFD);return cb;}
    private JLabel lbl(String t){JLabel l=new JLabel(t);l.setFont(FLB);l.setForeground(T2);return l;}
    private JLabel ch(String t,Color fg){JLabel l=new JLabel(t,SwingConstants.CENTER);l.setFont(FLB2);l.setForeground(fg);l.setBackground(BG3);l.setOpaque(true);l.setBorder(new EmptyBorder(5,5,5,5));return l;}
    private JSpinner sp2(int v,int mn,int mx){JSpinner sp=new JSpinner(new SpinnerNumberModel(v,mn,mx,1));sp.setFont(FFD);sp.setPreferredSize(new Dimension(72,32));return sp;}
    private JTextArea ra(Color fg){Font mf;try{mf=FMN.canDisplay('a')?FMN:FMN2;}catch(Exception e){mf=FMN2;}JTextArea ta=new JTextArea(9,60);ta.setFont(mf);ta.setBackground(BG2);ta.setForeground(fg);ta.setCaretColor(AMBER);ta.setEditable(false);ta.setBorder(new EmptyBorder(10,14,10,14));return ta;}
    private JScrollPane sw(JTextArea ta){JScrollPane sp=new JScrollPane(ta);sp.getViewport().setBackground(BG2);sp.setBorder(BorderFactory.createLineBorder(new Color(255,180,0,28),1,true));return sp;}
    private JPanel card2(String title,Color ac){ForgeCard p=new ForgeCard();p.setLayout(new BorderLayout(4,4));p.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(ac.getRed(),ac.getGreen(),ac.getBlue(),65),1,true),title,TitledBorder.LEFT,TitledBorder.TOP,FLB2,ac));JLabel h=new JLabel("← Cliquez Générer",SwingConstants.CENTER);h.setForeground(T3);h.setFont(FLB);p.add(h,BorderLayout.CENTER);return p;}
    private JPanel ip(String title,String sub,Color ac){ForgeCard p=new ForgeCard();p.setLayout(new BorderLayout(0,4));p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(ac.getRed(),ac.getGreen(),ac.getBlue(),55),1,true),new EmptyBorder(10,16,10,16)));JLabel t=new JLabel(title);t.setFont(FLB2);t.setForeground(ac);JLabel s=new JLabel(sub);s.setFont(FLB);s.setForeground(T3);p.add(t,BorderLayout.NORTH);p.add(s,BorderLayout.SOUTH);return p;}
    private JPanel tp(LayoutManager lm){JPanel p=new JPanel(lm);p.setOpaque(false);return p;}
    // text helpers
    private String bx(String t1,String t2,int W){String d="═".repeat(W);return"╔"+d+"╗\n"+ce(t1,W)+"\n"+ce(t2,W)+"\n╚"+d+"╝\n\n";}
    private String mb(String[][]rows,int W){String bar="─".repeat(W);StringBuilder sb=new StringBuilder("┌"+bar+"┐\n");for(String[]r:rows)sb.append(rl(r[0],r[1],W)).append("\n");sb.append("└").append(bar).append("┘\n");return sb.toString();}
    private String sh(String t,int W){return"\n"+t+"\n   "+"─".repeat(W-4)+"\n";}
    private String ce(String s,int W){int p=Math.max(0,W-s.length()),l=p/2,r=p-l;return"║"+" ".repeat(l)+s+" ".repeat(r)+"║";}
    private String rl(String label,String value,int W){String c="  "+label+"  :  "+value;int p=Math.max(0,W-c.length());return"│"+c+" ".repeat(p)+"│";}
    private String bar(double v,double mx,int len){if(mx<1e-12)return" ".repeat(len+2);int f=(int)Math.round(Math.abs(v)/mx*len);f=Math.max(0,Math.min(len,f));return"["+"█".repeat(f)+"░".repeat(len-f)+"]";}
    private String sb2(int n){String[]s={"₁","₂","₃","₄","₅","₆","₇","₈","₉","₁₀","₁₁","₁₂","₁₃","₁₄","₁₅"};return n<=s.length?s[n-1]:String.valueOf(n);}
    /**
     * Formatage rigoureux du résultat.
     * 1. Entier exact                : 42.0 → "42"
     * 2. Proche d'un entier (1e-10)  : -0.9999999999 → "-1"   (cos(π))
     * 3. Proche d'une fraction N/D simple (D≤8) : 0.5000000001 → "0.5"
     * 4. Sinon : 10 chiffres significatifs
     */
    private String fmtR(double v) {
        if (Double.isNaN(v))      return "Indéfini";
        if (Double.isInfinite(v)) return v > 0 ? "+∞" : "-∞";
        // Exact integer
        long ri = Math.round(v);
        if (Math.abs(v - ri) < 1e-9 * Math.max(1.0, Math.abs(v))) {
            return String.valueOf(ri);
        }
        // Simple fractions n/d, d ∈ {2,4,8,3,6,5,10}
        for (int d : new int[]{2,4,8,3,6,5,10}) {
            double scaled = v * d;
            long n = Math.round(scaled);
            if (Math.abs(scaled - n) < 1e-9 * Math.max(1.0, Math.abs(scaled))) {
                double exact = (double) n / d;
                // display as decimal if clean
                String s = String.valueOf(exact);
                return s;
            }
        }
        // Well-known constants check  (√2, √3, π, e…)
    Object[][] consts = {{Math.PI,"π"},{Math.E,"e"},{Math.sqrt(2),"√2"},{Math.sqrt(3),"√3"},{Math.sqrt(5),"√5"}};
        for (Object[] c : consts) {
            if (Math.abs(Math.abs(v) - (double)c[0]) < 1e-9) return (v < 0 ? "-" : "") + (String)c[1];
            if (Math.abs(Math.abs(v) - (double)c[0]/2) < 1e-9) return (v < 0 ? "-" : "") + (String)c[1] + "/2";
        }
        return String.format("%.10g", v);
    }
    private String fo2(double v,boolean ist){if(ist)return String.valueOf((long)Math.round(v));if(v==Math.floor(v)&&Math.abs(v)<1e12)return String.valueOf((long)v);return String.format("%.6g",v);}
    private String f4(double v){return String.format("%.4f",v);} private String f6(double v){return String.format("%.6f",v);}
    private double mav(double[]res,int n){double m=1.0;for(int i=0;i<n;i++)m=Math.max(m,Math.abs(res[i]));return m;}
    private double[][]rm(JTextField[][]f){double[][]m=new double[f.length][f[0].length];for(int i=0;i<f.length;i++)for(int j=0;j<f[0].length;j++){try{m[i][j]=Double.parseDouble(f[i][j].getText().trim());}catch(Exception e){m[i][j]=0;}}return m;}
    private double[][]tr(double[][]m){double[][]t=new double[m[0].length][m.length];for(int i=0;i<m.length;i++)for(int j=0;j<m[0].length;j++)t[j][i]=m[i][j];return t;}
    private String ms(double[][]m){StringBuilder sb=new StringBuilder();for(double[]row:m){sb.append("[");for(double v:row)sb.append(String.format(" %12.5g",v));sb.append(" ]\n");}return sb.toString();}
    private void clip(String t){java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new java.awt.datatransfer.StringSelection(t),null);}
    private void noSrv(String n){JOptionPane.showMessageDialog(this,"<html><b>"+n+"</b> non connecté.</html>","RMI",JOptionPane.WARNING_MESSAGE);}

    // ══════════════════════════════════════════════════════════════════════
    //  GRAPH CANVAS  — courbes · asymptotes · tangente
    // ══════════════════════════════════════════════════════════════════════
    static class GraphCanvas extends JPanel {
        String expr=""; double xMin=-10,xMax=10,yMin=-5,yMax=5;
        double[]yv,d1v,d2v,zeros; double[][]extrema;
        double[]vAsym,hAsym;   // NEW: asymptotes
        // Interaction
        double hoverX=Double.NaN,hoverTangY=Double.NaN,hoverTangSlope=Double.NaN;
        double tangX=Double.NaN,tangY=Double.NaN,tangSlope=Double.NaN; // locked tangent
        JLabel statusLabel; JCheckBox cbD1,cbD2;
        static final int ML=52,MR=20,MT=28,MB=34;

        GraphCanvas(JCheckBox cbD1,JCheckBox cbD2){
            this.cbD1=cbD1; this.cbD2=cbD2; setOpaque(false);
            setBorder(BorderFactory.createLineBorder(new Color(255,180,0,38),1,true));

            addMouseMotionListener(new MouseMotionAdapter(){
                @Override public void mouseMoved(MouseEvent e){
                    if(yv==null)return;
                    hoverX=pxToX(e.getX()); int idx=xToIdx(hoverX);
                    hoverTangY=yv[idx]; hoverTangSlope=d1v!=null?d1v[idx]:localDeriv(idx);
                    double fy=yv[idx],fd1=hoverTangSlope,fd2=d2v!=null?d2v[idx]:Double.NaN;
                    String s=String.format("  x = %.6g    f(x) = %.6g    f'(x) = %.6g",hoverX,fy,fd1);
                    if(!Double.isNaN(fd2))s+=String.format("    f''(x) = %.6g",fd2);
                    if(statusLabel!=null)statusLabel.setText(s);
                    repaint();
                }
                @SuppressWarnings("unused")
                public void mouseExited(MouseEvent e){hoverX=Double.NaN;if(statusLabel!=null)statusLabel.setText("  Survolez le graphe pour lire les valeurs  |  Cliquez pour tracer la tangente");repaint();}
            });
            addMouseListener(new MouseAdapter(){
                @Override public void mouseClicked(MouseEvent e){
                    if(yv==null)return;
                    tangX=pxToX(e.getX()); int idx=xToIdx(tangX);
                    tangY=yv[idx]; tangSlope=d1v!=null?d1v[idx]:localDeriv(idx);
                    if(statusLabel!=null)statusLabel.setText(String.format("  📐 Tangente verrouillée  en  x = %.6g  →  y = %.4g(x−%.4g) + %.4g  [f'=%.4g]",tangX,tangSlope,tangX,tangY,tangSlope));
                    repaint();
                }
            });
        }

        private double localDeriv(int idx){if(yv==null||yv.length<3)return Double.NaN;int i=Math.max(1,Math.min(yv.length-2,idx));double dx=(xMax-xMin)/(yv.length-1);return(yv[i+1]-yv[i-1])/(2*dx);}

        void setData(String expr,double xMin,double xMax,double[]yv,double[]zeros,double[][]extrema,double[]d1v,double[]d2v,double[]vAsym,double[]hAsym){
            this.expr=expr;this.xMin=xMin;this.xMax=xMax;
            this.yv=yv;this.zeros=zeros;this.extrema=extrema;this.d1v=d1v;this.d2v=d2v;
            this.vAsym=vAsym;this.hAsym=hAsym;
            // Auto-scale y
            double mn=Double.MAX_VALUE,mx=-Double.MAX_VALUE;
            double[][]all={yv,d1v,d2v};for(double[]arr:all)if(arr!=null)for(double y:arr)if(!Double.isNaN(y)&&!Double.isInfinite(y)&&Math.abs(y)<1e7){mn=Math.min(mn,y);mx=Math.max(mx,y);}
            if(mn==Double.MAX_VALUE){mn=-5;mx=5;}
            double mg=(mx-mn)*0.15+0.5;yMin=mn-mg;yMax=mx+mg;
            tangX=Double.NaN;hoverX=Double.NaN;hoverTangY=Double.NaN;hoverTangSlope=Double.NaN;
            repaint();
        }
        void reset(){expr="";yv=null;d1v=null;d2v=null;zeros=null;extrema=null;vAsym=null;hAsym=null;tangX=Double.NaN;hoverX=Double.NaN;hoverTangY=Double.NaN;hoverTangSlope=Double.NaN;repaint();}

        int W(){return getWidth();}int H(){return getHeight();}
        int xToPx(double x){return ML+(int)((x-xMin)/(xMax-xMin)*(W()-ML-MR));}
        int yToPx(double y){return MT+(int)((yMax-y)/(yMax-yMin)*(H()-MT-MB));}
        double pxToX(int px){return xMin+(px-ML)*1.0/(W()-ML-MR)*(xMax-xMin);}
        int xToIdx(double x){if(yv==null)return 0;int i=(int)((x-xMin)/(xMax-xMin)*(yv.length-1));return Math.max(0,Math.min(yv.length-1,i));}

        @Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int W=W(),H=H();
            g2.setColor(BG2);g2.fillRoundRect(0,0,W,H,14,14);
            if(yv==null){g2.setFont(new Font("Segoe UI Emoji",Font.PLAIN,14));g2.setColor(T3);String msg="Saisissez f(x) puis ▶ Analyser";FontMetrics fm=g2.getFontMetrics();g2.drawString(msg,(W-fm.stringWidth(msg))/2,H/2);g2.dispose();return;}

            // ── Grid ─────────────────────────────────────────────────────
            g2.setStroke(new BasicStroke(.5f,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER,10f,new float[]{3f},0f));
            int nG=8;
            for(int i=0;i<=nG;i++){double gx=xMin+i*(xMax-xMin)/nG,gy=yMin+i*(yMax-yMin)/nG;g2.setColor(new Color(255,180,0,14));g2.drawLine(xToPx(gx),MT,xToPx(gx),H-MB);g2.drawLine(ML,yToPx(gy),W-MR,yToPx(gy));}

            // ── Axes ──────────────────────────────────────────────────────
            g2.setStroke(new BasicStroke(1.3f));g2.setColor(new Color(255,180,0,75));
            if(yMin<=0&&yMax>=0)g2.drawLine(ML,yToPx(0),W-MR,yToPx(0));
            if(xMin<=0&&xMax>=0)g2.drawLine(xToPx(0),MT,xToPx(0),H-MB);

            // ── Tick labels ───────────────────────────────────────────────
            g2.setFont(new Font("Segoe UI Emoji",Font.PLAIN,9));g2.setColor(T3);FontMetrics fm9=g2.getFontMetrics();
            for(int i=0;i<=nG;i+=2){double gx=xMin+i*(xMax-xMin)/nG,gy=yMin+i*(yMax-yMin)/nG;String lx=String.format("%.3g",gx),ly=String.format("%.3g",gy);int axY=(yMin<=0&&yMax>=0)?yToPx(0)+12:H-MB+12;g2.drawString(lx,xToPx(gx)-fm9.stringWidth(lx)/2,axY);int axX=(xMin<=0&&xMax>=0)?xToPx(0)-fm9.stringWidth(ly)-4:ML-fm9.stringWidth(ly)-3;g2.drawString(ly,axX,yToPx(gy)+4);}

            // ── ASYMPTOTES VERTICALES  (dashed coral, drawn BEHIND curves) ─
            if(vAsym!=null){
                float[]dash={7f,4f};
                g2.setStroke(new BasicStroke(1.8f,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER,10f,dash,0f));
                g2.setFont(new Font("Segoe UI Emoji",Font.BOLD,9));
                for(double xa:vAsym){
                    if(xa<xMin||xa>xMax)continue;
                    int px=xToPx(xa);
                    g2.setColor(new Color(255,80,80,160));
                    g2.drawLine(px,MT,px,H-MB);
                    g2.setColor(new Color(255,140,140));
                    g2.drawString("x="+fg3(xa),px+3,MT+11);
                }
            }

            // ── ASYMPTOTES HORIZONTALES  (dashed amber/gold, drawn BEHIND) ─
            if(hAsym!=null){
                float[]dash={10f,4f};
                g2.setStroke(new BasicStroke(1.8f,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER,10f,dash,0f));
                g2.setFont(new Font("Segoe UI Emoji",Font.BOLD,9));
                for(double ya:hAsym){
                    if(ya<yMin||ya>yMax)continue;
                    int py=yToPx(ya);
                    g2.setColor(new Color(255,165,0,160));
                    g2.drawLine(ML,py,W-MR,py);
                    g2.setColor(GOLD);
                    FontMetrics fm=g2.getFontMetrics();
                    String lab="y="+fg3(ya); g2.drawString(lab,W-MR-fm.stringWidth(lab)-2,py-3);
                }
            }

            // ── Curves (f, f', f'') ───────────────────────────────────────
            drawCurve(g2,yv,AMBER,2.4f,false);
            if(cbD1.isSelected()&&d1v!=null)drawCurve(g2,d1v,MINT,  1.7f,true);
            if(cbD2.isSelected()&&d2v!=null)drawCurve(g2,d2v,LILAC, 1.7f,true);

            // ── Zeros ─────────────────────────────────────────────────────
            if(zeros!=null){g2.setFont(new Font("Segoe UI Emoji",Font.PLAIN,9));for(double z:zeros){int px=xToPx(z),py=yToPx(0);g2.setColor(new Color(255,70,70,210));g2.fillOval(px-5,py-5,10,10);g2.setColor(new Color(255,200,200));g2.drawOval(px-6,py-6,12,12);g2.setColor(ROSE);g2.drawString(fg3(z),px+8,py-5);}}

            // ── Extrema ───────────────────────────────────────────────────
            if(extrema!=null){for(double[]ex:extrema){int px=xToPx(ex[0]),py=yToPx(ex[1]);boolean isMax=ex[2]>0;Color ec=isMax?TEAL:ICE;int[]xs={px,px+6,px,px-6},ys={py-7,py,py+7,py};g2.setColor(new Color(ec.getRed(),ec.getGreen(),ec.getBlue(),180));g2.fillPolygon(xs,ys,4);g2.setColor(ec);g2.setStroke(new BasicStroke(1.2f));g2.drawPolygon(xs,ys,4);g2.setFont(new Font("Segoe UI Emoji",Font.PLAIN,9));g2.setColor(ec);g2.drawString((isMax?"▲":"▼")+String.format("(%.3g,%.3g)",ex[0],ex[1]),px+9,(isMax?py-3:py+11));}}

            // ── Hover tangent PREVIEW (light dashed) ──────────────────────
            if(!Double.isNaN(hoverX)&&!Double.isNaN(hoverTangY)&&!Double.isInfinite(hoverTangY)&&!Double.isNaN(hoverTangSlope)&&!Double.isInfinite(hoverTangSlope)){
                double tx1=xMin,ty1=hoverTangY+hoverTangSlope*(tx1-hoverX);
                double tx2=xMax,ty2=hoverTangY+hoverTangSlope*(tx2-hoverX);
                int py1=yToPx(ty1),py2=yToPx(ty2);
                g2.setColor(new Color(255,255,80,38));
                g2.setStroke(new BasicStroke(1.3f,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER,10f,new float[]{4f,4f},0f));
                if(Math.abs(py1)<H*6&&Math.abs(py2)<H*6)g2.drawLine(xToPx(tx1),py1,xToPx(tx2),py2);
            }

            // ── TANGENTE VERROUILLÉE (click) — solid bright yellow ─────────
            if(!Double.isNaN(tangX)&&!Double.isNaN(tangY)&&!Double.isNaN(tangSlope)){
                double tx1=xMin,ty1=tangY+tangSlope*(tx1-tangX);
                double tx2=xMax,ty2=tangY+tangSlope*(tx2-tangX);
                int py1=yToPx(ty1),py2=yToPx(ty2);
                g2.setColor(new Color(255,240,80,220));
                g2.setStroke(new BasicStroke(2.2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                if(Math.abs(py1)<H*6&&Math.abs(py2)<H*6)g2.drawLine(xToPx(tx1),py1,xToPx(tx2),py2);
                // Contact point circle
                int px=xToPx(tangX),py=yToPx(tangY);
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(new Color(255,255,150,220));g2.drawOval(px-6,py-6,12,12);
                g2.setColor(AMBER);g2.fillOval(px-3,py-3,6,6);
                // Equation label with background
                g2.setFont(new Font("Segoe UI Emoji",Font.BOLD,10));g2.setColor(new Color(255,240,80));
                String eq=String.format("T: y = %.3g·(x−%.3g) + %.3g",tangSlope,tangX,tangY);
                FontMetrics fm=g2.getFontMetrics();
                int lx=Math.min(px+12,W-MR-fm.stringWidth(eq)-4);
                int ly=py>MT+28?py-10:py+20;
                g2.setColor(new Color(20,14,8,195));g2.fillRoundRect(lx-3,ly-fm.getAscent(),fm.stringWidth(eq)+6,fm.getHeight()+2,4,4);
                g2.setColor(new Color(255,240,80));g2.drawString(eq,lx,ly);
                // derivative label
                g2.setFont(new Font("Segoe UI Emoji",Font.PLAIN,9));g2.setColor(new Color(255,230,120));
                g2.drawString(String.format("f'(x₀) = %.5g",tangSlope),lx,ly+fm.getHeight());
            }

            // ── Hover crosshair ────────────────────────────────────────────
            if(!Double.isNaN(hoverX)){
                int px=xToPx(hoverX);
                g2.setColor(new Color(255,180,0,22));
                g2.setStroke(new BasicStroke(1f,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER,10f,new float[]{2f},0f));
                g2.drawLine(px,MT,px,H-MB);
                if(yv!=null){double fy=yv[xToIdx(hoverX)];if(!Double.isNaN(fy)&&!Double.isInfinite(fy)){int py2=yToPx(fy);if(py2>=MT&&py2<=H-MB){g2.drawLine(ML,py2,W-MR,py2);g2.setColor(new Color(255,180,0,170));g2.setStroke(new BasicStroke(1.4f));g2.drawOval(px-3,py2-3,6,6);}}}
            }

            // ── Legend ────────────────────────────────────────────────────
            int ly2=MT+14;
            drawLegend(g2,ML+6,ly2,"f(x) = "+expr,AMBER); ly2+=15;
            if(cbD1.isSelected()&&d1v!=null){drawLegend(g2,ML+6,ly2,"f'(x)",MINT);ly2+=15;}
            if(cbD2.isSelected()&&d2v!=null){drawLegend(g2,ML+6,ly2,"f''(x)",LILAC);ly2+=15;}
            if(vAsym!=null&&vAsym.length>0){drawLegend(g2,ML+6,ly2,"Asympt. vert. ("+vAsym.length+")",new Color(255,120,120));ly2+=15;}
            if(hAsym!=null&&hAsym.length>0){drawLegend(g2,ML+6,ly2,"Asympt. horiz. ("+hAsym.length+")",GOLD);}

            g2.dispose();
        }

        private void drawCurve(Graphics2D g2,double[]data,Color c,float stroke,boolean dashed){
            int n=data.length;if(n<2)return;
            if(dashed)g2.setStroke(new BasicStroke(stroke,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND,10f,new float[]{5f,3f},0f));
            else      g2.setStroke(new BasicStroke(stroke,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g2.setColor(c); boolean lastOk=false;int lpx=0,lpy=0;
            for(int i=0;i<n;i++){double y=data[i];if(Double.isNaN(y)||Double.isInfinite(y)||Math.abs(y)>1e7){lastOk=false;continue;}double x=xMin+i*(xMax-xMin)/(n-1);int px=xToPx(x),py=yToPx(y);if(py<-H()||py>2*H()){lastOk=false;continue;}if(lastOk&&Math.abs(py-lpy)<H()*4)g2.drawLine(lpx,lpy,px,py);lpx=px;lpy=py;lastOk=true;}
        }
        private void drawLegend(Graphics2D g2,int x,int y,String text,Color c){g2.setFont(new Font("Segoe UI Emoji",Font.BOLD,9));FontMetrics fm=g2.getFontMetrics();g2.setColor(new Color(BG2.getRed(),BG2.getGreen(),BG2.getBlue(),175));g2.fillRoundRect(x-2,y-fm.getAscent(),fm.stringWidth(text)+18,fm.getHeight()+2,4,4);g2.setColor(c);g2.drawString("━ ",x,y);g2.setColor(T2);g2.drawString(text,x+14,y);}
        private String fg3(double v){return String.format("%.3g",v);}
    }

    // ══════════════════════════════════════════════════════════════════════
    //  COMPONENT LIBRARY
    // ══════════════════════════════════════════════════════════════════════

    /** Vertical sidebar navigation — 210 px */
    static class ForgeSidebar extends JPanel {
        static final int SW=210,TAB_START=110,TAB_H=44;
        final String[]tabs;final boolean cB,cA;int sel=0,hov=-1;
        ForgeSidebar(String[]tabs,boolean cB,boolean cA){this.tabs=tabs;this.cB=cB;this.cA=cA;setPreferredSize(new Dimension(SW,0));setBackground(SBG);setOpaque(true);addMouseListener(new MouseAdapter(){@Override public void mouseClicked(MouseEvent e){int i=idx(e.getY());if(i>=0&&i!=sel){int old=sel;sel=i;firePropertyChange("tab",old,sel);repaint();}}@Override public void mouseExited(MouseEvent e){hov=-1;repaint();}});addMouseMotionListener(new MouseMotionAdapter(){@Override public void mouseMoved(MouseEvent e){int i=idx(e.getY());if(i!=hov){hov=i;repaint();}}});}
        private int idx(int y){if(y<TAB_START)return-1;int i=(y-TAB_START)/TAB_H;return(i>=0&&i<tabs.length)?i:-1;}
        @Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);int H=getHeight();
            g2.setColor(SBG);g2.fillRect(0,0,SW,H);
            GradientPaint edge=new GradientPaint(SW-1,0,new Color(255,180,0,0),SW-1,H*2/3,new Color(255,180,0,45));g2.setPaint(edge);g2.fillRect(SW-2,0,2,H);
            RadialGradientPaint orb=new RadialGradientPaint(new Point2D.Float(SW/2f,58f),72f,new float[]{0f,1f},new Color[]{new Color(255,149,0,44),new Color(255,149,0,0)});g2.setPaint(orb);g2.fillOval(SW/2-72,58-72,144,144);
            g2.setFont(new Font("Segoe UI Emoji",Font.PLAIN,26));FontMetrics fm=g2.getFontMetrics();String ico="⚒";g2.setColor(AMBER);g2.drawString(ico,(SW-fm.stringWidth(ico))/2,48);
            g2.setFont(new Font("Segoe UI Emoji",Font.BOLD,12));fm=g2.getFontMetrics();String nm="Calc Scientifique";g2.setColor(T1);g2.drawString(nm,(SW-fm.stringWidth(nm))/2,66);
            g2.setFont(new Font("Segoe UI Emoji",Font.PLAIN,9));fm=g2.getFontMetrics();g2.setColor(T3);
            g2.setColor(new Color(255,180,0,25));g2.drawLine(12,94,SW-12,94);
            g2.setFont(new Font("Segoe UI Emoji",Font.BOLD,11));fm=g2.getFontMetrics();
            for(int i=0;i<tabs.length;i++){int ty=TAB_START+i*TAB_H;boolean s=(i==sel),h=(i==hov);if(s){GradientPaint pill=new GradientPaint(10,ty+6,new Color(255,149,0,88),SW-10,ty+6,new Color(255,184,0,52));g2.setPaint(pill);g2.fillRoundRect(10,ty+6,SW-20,TAB_H-12,12,12);g2.setColor(new Color(255,180,0,55));g2.setStroke(new BasicStroke(1f));g2.drawRoundRect(10,ty+6,SW-20,TAB_H-12,12,12);GradientPaint bar2=new GradientPaint(0,ty+12,EMBER,0,ty+TAB_H-12,AMBER);g2.setPaint(bar2);g2.setStroke(new BasicStroke(3.5f));g2.drawLine(1,ty+13,1,ty+TAB_H-13);}else if(h){g2.setColor(new Color(255,180,0,14));g2.fillRoundRect(10,ty+6,SW-20,TAB_H-12,12,12);}int sw=fm.stringWidth(tabs[i]);g2.setFont(new Font("Segoe UI Emoji",Font.BOLD,11));g2.setColor(s?T1:h?T2:T3);g2.drawString(tabs[i],(SW-sw)/2,ty+TAB_H/2+(fm.getAscent()-fm.getDescent())/2);}
            int by=H-55;g2.setColor(new Color(255,180,0,20));g2.drawLine(12,by,SW-12,by);
            g2.setFont(new Font("Segoe UI Emoji",Font.PLAIN,9));fm=g2.getFontMetrics();
            String b1=(cB?"● ":"○ ")+"Basic :1099",b2=(cA?"● ":"○ ")+"Advanced :1100";
            g2.setColor(cB?TEAL:LAVA);g2.drawString(b1,(SW-fm.stringWidth(b1))/2,by+17);
            g2.setColor(cA?TEAL:LAVA);g2.drawString(b2,(SW-fm.stringWidth(b2))/2,by+33);
            g2.dispose();
        }
    }

    /** Glass card */
    static class ForgeCard extends JPanel {
        ForgeCard(){setOpaque(false);}
        @Override protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int W=getWidth(),H=getHeight();g2.setColor(new Color(18,12,7,215));g2.fillRoundRect(0,0,W,H,14,14);GradientPaint sh=new GradientPaint(0,0,new Color(255,180,0,15),0,H/3,new Color(255,180,0,0));g2.setPaint(sh);g2.fillRoundRect(1,1,W-2,H/2,12,12);g2.setColor(new Color(255,180,0,26));g2.setStroke(new BasicStroke(1f));g2.drawRoundRect(0,0,W-1,H-1,14,14);g2.dispose();}
    }

    /** Ember button */
    static class EmberButton extends JButton {
        final Color bg,fg;final boolean grad;
        EmberButton(String text,Color bg,Color fg,boolean grad){super(text);this.bg=bg;this.fg=fg;this.grad=grad;setOpaque(false);setContentAreaFilled(false);setBorderPainted(false);setFocusPainted(false);setFont(FBT);setForeground(fg);setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));}
        @Override protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);boolean h=getModel().isRollover(),pr=getModel().isPressed();int W=getWidth(),H=getHeight();
            Font f=getFont(); if(f==null || f.canDisplayUpTo(getText()) != -1){
                g2.setFont(new Font("Segoe UI Emoji",Font.PLAIN,f==null?12:f.getSize()));
            } else { g2.setFont(f); }
            if(h){g2.setColor(new Color(fg.getRed(),fg.getGreen(),fg.getBlue(),18));g2.fillRoundRect(-4,-4,W+8,H+8,18,18);}if(grad){g2.setPaint(new GradientPaint(0,0,pr?dk(GOLD):h?br(GOLD):GOLD,W,0,pr?dk(AMBER):h?br(AMBER):AMBER));}else{g2.setColor(pr?dk(bg):h?br(bg):bg);}g2.fillRoundRect(0,0,W,H,10,10);g2.setColor(new Color(255,255,255,h?10:4));g2.fillRoundRect(1,1,W-2,H/2,8,8);g2.setColor(new Color(fg.getRed(),fg.getGreen(),fg.getBlue(),h?75:25));g2.setStroke(new BasicStroke(h?1.5f:.8f));g2.drawRoundRect(0,0,W-1,H-1,10,10);g2.setColor(grad?new Color(18,12,5):fg);FontMetrics fm=g2.getFontMetrics();int tx=(W-fm.stringWidth(getText()))/2+(pr?1:0),ty=(H-fm.getHeight())/2+fm.getAscent()+(pr?1:0);g2.drawString(getText(),tx,ty);g2.dispose();}
        static Color br(Color c){return new Color(Math.min(255,c.getRed()+26),Math.min(255,c.getGreen()+21),Math.min(255,c.getBlue()+14));}
        static Color dk(Color c){return new Color(Math.max(0,c.getRed()-20),Math.max(0,c.getGreen()-16),Math.max(0,c.getBlue()-10));}
    }

    // ══════════════════════════════════════════════════════════════════════
    //  HISTORY PANEL  — panneau historique à droite de la calculatrice
    // ══════════════════════════════════════════════════════════════════════
    /**
     * Affiche la liste des calculs précédents (plus récent en haut).
     * Chaque ligne est une carte cliquable :  cliquer réinjecte l'expression
     * dans tfExpr.   Bouton "Tout effacer" en bas.
     */
    class HistoryPanel extends JPanel {
        private final JPanel itemsContainer;
        private final JScrollPane scroll;

        HistoryPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(0,6));

            // ── Header ────────────────────────────────────────────────
            JPanel header = new JPanel(new BorderLayout(6,0));
            header.setOpaque(false);
            JLabel title = new JLabel("🕘  Historique");
            title.setFont(new Font("Segoe UI Emoji",Font.BOLD,13));
            title.setForeground(AMBER);
            EmberButton clrBtn = new EmberButton("✕  Effacer",BC,ROSE,false);
            clrBtn.setFont(new Font("Segoe UI Emoji",Font.BOLD,10));
            clrBtn.addActionListener(e->{ history.clear(); refresh(); });
            header.add(title, BorderLayout.WEST);
            header.add(clrBtn,BorderLayout.EAST);
            add(header,BorderLayout.NORTH);

            // ── Items container (scrollable) ──────────────────────────
            itemsContainer = new JPanel();
            itemsContainer.setOpaque(false);
            itemsContainer.setLayout(new BoxLayout(itemsContainer, BoxLayout.Y_AXIS));

            scroll = new JScrollPane(itemsContainer);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.setBorder(BorderFactory.createLineBorder(new Color(255,180,0,30),1,true));
            scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            add(scroll, BorderLayout.CENTER);

            // Placeholder initial
            showPlaceholder();
        }

        private void showPlaceholder(){
            itemsContainer.removeAll();
            JLabel ph=new JLabel("<html><center>Aucun calcul<br>pour l'instant</center></html>");
            ph.setFont(new Font("Segoe UI Emoji",Font.PLAIN,11));
            ph.setForeground(T3);
            ph.setHorizontalAlignment(SwingConstants.CENTER);
            ph.setAlignmentX(Component.CENTER_ALIGNMENT);
            ph.setBorder(new EmptyBorder(24,8,8,8));
            itemsContainer.add(ph);
            itemsContainer.revalidate(); itemsContainer.repaint();
        }

        /** Reconstruit la liste des items. Appelé après chaque calcul. */
        void refresh(){
            itemsContainer.removeAll();
            if(history.isEmpty()){ showPlaceholder(); return; }

            for(int i=0;i<history.size();i++){
                final String[] entry = history.get(i);
                final int idx = i;
                itemsContainer.add(makeItem(entry, idx));
                itemsContainer.add(Box.createVerticalStrut(4));
            }
            itemsContainer.add(Box.createVerticalGlue());
            itemsContainer.revalidate(); itemsContainer.repaint();
            // Scroll to top (most recent)
            SwingUtilities.invokeLater(()->scroll.getVerticalScrollBar().setValue(0));
        }

        /** Crée une carte pour un seul calcul. */
        private JPanel makeItem(String[] entry, int idx){
            String expr=entry[0], res=entry[1];
            JPanel card = new JPanel(new BorderLayout(4,2)){
                boolean hover=false;
                {
                    setOpaque(false);
                    setBorder(new EmptyBorder(7,10,7,10));
                    setMaximumSize(new Dimension(Integer.MAX_VALUE,62));
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    addMouseListener(new MouseAdapter(){
                        @Override public void mouseEntered(MouseEvent e){hover=true;repaint();}
                        @Override public void mouseExited(MouseEvent e){hover=false;repaint();}
                        @Override public void mouseClicked(MouseEvent e){
                            // Réinjecte l'expression dans le champ de saisie
                            tfExpr.setText(expr);
                            tfExpr.requestFocus();
                        }
                    });
                }
                @Override protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    Color bg=hover?new Color(40,28,14,230):new Color(25,18,10,200);
                    g2.setColor(bg); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                    Color border=hover?new Color(255,180,0,90):new Color(255,180,0,28);
                    g2.setColor(border);g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                    // Left accent bar (only for the most recent item)
                    if(idx==0){
                        g2.setColor(AMBER); g2.setStroke(new BasicStroke(2.5f));
                        g2.drawLine(2,6,2,getHeight()-6);
                    }
                    g2.dispose();
                }
            };

            // Expression label (top, dimmed)
            JLabel exprLbl=new JLabel(expr);
            exprLbl.setFont(new Font("Segoe UI Emoji",Font.PLAIN,11));
            exprLbl.setForeground(T3);
            exprLbl.setToolTipText(expr);

            // Result label (bottom, bright)
            JLabel resLbl=new JLabel("= "+res);
            resLbl.setFont(new Font("Segoe UI Emoji",Font.BOLD,14));
            resLbl.setForeground(idx==0?AMBER:T1);

            // Badge index (top-right)
            JLabel numLbl=new JLabel("#"+(idx+1));
            numLbl.setFont(new Font("Segoe UI Emoji",Font.PLAIN,9));
            numLbl.setForeground(T4);

            // Delete button (small ✕ on right)
            JButton del=new JButton("✕");
            del.setFont(new Font("Segoe UI Emoji",Font.PLAIN,9));
            del.setForeground(T3); del.setBorderPainted(false);
            del.setContentAreaFilled(false); del.setFocusPainted(false);
            del.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            del.setToolTipText("Supprimer");
            del.addActionListener(e->{ history.remove(idx); refresh(); });
            del.addMouseListener(new MouseAdapter(){
                @Override public void mouseEntered(MouseEvent e){del.setForeground(ROSE);}
                @Override public void mouseExited(MouseEvent e) {del.setForeground(T3);}
            });

            JPanel top=new JPanel(new BorderLayout(2,0)); top.setOpaque(false);
            top.add(exprLbl,BorderLayout.CENTER);
            JPanel topR=new JPanel(new FlowLayout(FlowLayout.RIGHT,2,0)); topR.setOpaque(false);
            topR.add(numLbl); topR.add(del);
            top.add(topR,BorderLayout.EAST);

            card.add(top,     BorderLayout.NORTH);
            card.add(resLbl,  BorderLayout.CENTER);
            return card;
        }

        @Override protected void paintComponent(Graphics g){
            // Fond du panneau
            Graphics2D g2=(Graphics2D)g.create();
            g2.setColor(new Color(14,10,6,180));
            g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
            g2.setColor(new Color(255,180,0,22));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
            g2.dispose();
        }
    }

    public static void main(String[]args){
        try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}
        SwingUtilities.invokeLater(CalculatriceScientifiqueGUI::new);
    }
}
