import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;

public class CalculServiceAdvancedImpl extends UnicastRemoteObject implements CalculServiceAdvanced {

    private static final double EPSILON = 1e-12;
    private static final double BIG_M   = 1e7;

    public CalculServiceAdvancedImpl() throws RemoteException { super(); }

    // ════════════════════════════════════════════════════════════════════════
    // MATRICES  (inchangé)
    // ════════════════════════════════════════════════════════════════════════
    public double[][] addMatrix(double[][] a, double[][] b) throws RemoteException {
        if(a.length!=b.length||a[0].length!=b[0].length) throw new RemoteException("Matrices de tailles différentes");
        double[][]r=new double[a.length][a[0].length];
        for(int i=0;i<a.length;i++) for(int j=0;j<a[0].length;j++) r[i][j]=a[i][j]+b[i][j];
        return r;
    }
    public double[][] multiplyMatrix(double[][] a, double[][] b) throws RemoteException {
        if(a[0].length!=b.length) throw new RemoteException("Dimensions incompatibles");
        double[][]r=new double[a.length][b[0].length];
        for(int i=0;i<a.length;i++) for(int j=0;j<b[0].length;j++) for(int k=0;k<a[0].length;k++) r[i][j]+=a[i][k]*b[k][j];
        return r;
    }
    public double determinant(double[][] m) throws RemoteException {
        if(m.length!=m[0].length) throw new RemoteException("Matrice non carrée");
        return det(m);
    }
    private double det(double[][] m) {
        int n=m.length;
        if(n==1) return m[0][0];
        if(n==2) return m[0][0]*m[1][1]-m[0][1]*m[1][0];
        double d=0;
        for(int i=0;i<n;i++){double[][]s=new double[n-1][n-1];for(int r=1;r<n;r++)for(int c=0,col=0;c<n;c++)if(c!=i)s[r-1][col++]=m[r][c];d+=Math.pow(-1,i)*m[0][i]*det(s);}
        return d;
    }

    // ════════════════════════════════════════════════════════════════════════
    // SYSTÈME Ax = b — LU  (inchangé)
    // ════════════════════════════════════════════════════════════════════════
    public double[] solveLinearSystem(double[][] A, double[] b) throws RemoteException {
        int n=A.length;
        if(n==0) throw new RemoteException("Système vide.");
        if(A[0].length!=n) throw new RemoteException("A doit être carrée.");
        if(b.length!=n)    throw new RemoteException("b doit avoir "+n+" composantes.");
        double[][]LU=new double[n][n];int[]piv=new int[n];
        for(int i=0;i<n;i++){System.arraycopy(A[i],0,LU[i],0,n);piv[i]=i;}
        for(int k=0;k<n;k++){int mr=k;double mv=Math.abs(LU[k][k]);for(int i=k+1;i<n;i++)if(Math.abs(LU[i][k])>mv){mv=Math.abs(LU[i][k]);mr=i;}if(mr!=k){double[]t=LU[k];LU[k]=LU[mr];LU[mr]=t;int t2=piv[k];piv[k]=piv[mr];piv[mr]=t2;}if(Math.abs(LU[k][k])<EPSILON)throw new RemoteException(Math.abs(b[piv[k]])>EPSILON?"Système INCOMPATIBLE.":"Infinité de solutions.");for(int i=k+1;i<n;i++){LU[i][k]/=LU[k][k];for(int j=k+1;j<n;j++)LU[i][j]-=LU[i][k]*LU[k][j];}}
        double[]y=new double[n];for(int i=0;i<n;i++){y[i]=b[piv[i]];for(int j=0;j<i;j++)y[i]-=LU[i][j]*y[j];}
        double[]x=new double[n];for(int i=n-1;i>=0;i--){x[i]=y[i];for(int j=i+1;j<n;j++)x[i]-=LU[i][j]*x[j];x[i]/=LU[i][i];}
        for(int it=0;it<5;it++){double[]r=new double[n];double nr=0;for(int i=0;i<n;i++){r[i]=b[i];for(int j=0;j<n;j++)r[i]-=A[i][j]*x[j];nr=Math.max(nr,Math.abs(r[i]));}if(nr<EPSILON)break;double[]ry=new double[n];for(int i=0;i<n;i++){ry[i]=r[piv[i]];for(int j=0;j<i;j++)ry[i]-=LU[i][j]*ry[j];}double[]dx=new double[n];for(int i=n-1;i>=0;i--){dx[i]=ry[i];for(int j=i+1;j<n;j++)dx[i]-=LU[i][j]*dx[j];dx[i]/=LU[i][i];}for(int i=0;i<n;i++)x[i]+=dx[i];}
        double nA=0;for(double[]row:A){double s=0;for(double v:row)s+=Math.abs(v);nA=Math.max(nA,s);}
        double nI=0;for(int col=0;col<Math.min(n,8);col++){double[]e=new double[n];e[col]=1;double[]ey=new double[n];for(int i=0;i<n;i++){ey[i]=e[piv[i]];for(int j=0;j<i;j++)ey[i]-=LU[i][j]*ey[j];}double[]ex=new double[n];for(int i=n-1;i>=0;i--){ex[i]=ey[i];for(int j=i+1;j<n;j++)ex[i]-=LU[i][j]*ex[j];ex[i]/=LU[i][i];}double s=0;for(double v:ex)s+=Math.abs(v);nI=Math.max(nI,s);}
        double cond=nA*nI,mr2=0;for(int i=0;i<n;i++){double r=b[i];for(int j=0;j<n;j++)r-=A[i][j]*x[j];mr2=Math.max(mr2,Math.abs(r));}
        if(mr2>1e-4) throw new RemoteException(String.format("Résidu trop élevé (%.2e). Cond≈%.2e.",mr2,cond));
        double[]res=new double[n+2];System.arraycopy(x,0,res,0,n);res[n]=cond;res[n+1]=mr2;return res;
    }

    // ════════════════════════════════════════════════════════════════════════
    // OPTIMISATION LP / ILP  (inchangé)
    // ════════════════════════════════════════════════════════════════════════
    public double[] solveLinearProgram(double[] cO, double[][] AO, double[] bO,
                                       String[] ops, boolean max, boolean intSol) throws RemoteException {
        int n=cO.length,m=AO.length;
        if(n==0||m==0) throw new RemoteException("Problème vide.");
        if(AO[0].length!=n) throw new RemoteException("A : "+n+" colonnes attendues.");
        if(bO.length!=m)    throw new RemoteException("b : "+m+" éléments attendus.");
        if(ops.length!=m)   throw new RemoteException("Opérateurs : "+m+" attendus.");
        if(intSol) return branchAndBound(cO,AO,bO,ops,max,n);
        double[]lp=solveLP(cO,AO,bO,ops,max,n);
        double[]res=new double[n+3];System.arraycopy(lp,0,res,0,n+1);res[n+1]=0;res[n+2]=lp[n+1];return res;
    }
    private double[] solveLP(double[]cO,double[][]AO,double[]bO,String[]ops,boolean max,int n) throws RemoteException {
        int m=AO.length;double[]b=bO.clone();double[][]A=new double[m][];String[]op=ops.clone();for(int i=0;i<m;i++)A[i]=AO[i].clone();
        for(int i=0;i<m;i++){if(b[i]<0){b[i]=-b[i];for(int j=0;j<n;j++)A[i][j]=-A[i][j];if("<=".equals(op[i]))op[i]=">=";else if(">=".equals(op[i]))op[i]="<=";}}
        int nS=0,nA2=0;for(String o:op){if("<=".equals(o))nS++;else if(">=".equals(o)){nS++;nA2++;}else nA2++;}
        int nT=n+nS+nA2;double[]c=new double[nT];for(int j=0;j<n;j++)c[j]=max?-cO[j]:cO[j];
        double[][]tab=new double[m+1][nT+1];int[]base=new int[m];int si=n,ai=n+nS;
        for(int i=0;i<m;i++){for(int j=0;j<n;j++)tab[i][j]=A[i][j];tab[i][nT]=b[i];if("<=".equals(op[i])){tab[i][si]=1;base[i]=si++;}else if(">=".equals(op[i])){tab[i][si++]=-1;tab[i][ai]=1;c[ai]=BIG_M;base[i]=ai++;}else{tab[i][ai]=1;c[ai]=BIG_M;base[i]=ai++;}}
        for(int j=0;j<nT;j++)tab[m][j]=c[j];for(int i=0;i<m;i++)if(c[base[i]]>0){double cb=c[base[i]];for(int j=0;j<=nT;j++)tab[m][j]-=cb*tab[i][j];}
        int it=0;while(it<60000){int en=-1;double mrc=-1e-9;for(int j=0;j<nT;j++)if(tab[m][j]<mrc){mrc=tab[m][j];en=j;}if(en==-1)break;int lv=-1;double mr2=Double.MAX_VALUE;for(int i=0;i<m;i++)if(tab[i][en]>1e-9){double r=tab[i][nT]/tab[i][en];if(r<mr2-1e-9){mr2=r;lv=i;}}if(lv==-1)throw new RemoteException("NON BORNÉ.");base[lv]=en;double pv=tab[lv][en];for(int j=0;j<=nT;j++)tab[lv][j]/=pv;for(int i=0;i<=m;i++){if(i==lv)continue;double f=tab[i][en];if(Math.abs(f)>1e-15)for(int j=0;j<=nT;j++)tab[i][j]-=f*tab[lv][j];}it++;}
        for(int i=0;i<m;i++)if(base[i]>=n+nS&&tab[i][nT]>1e-6)throw new RemoteException("INFAISABLE.");
        double[]x=new double[n];for(int i=0;i<m;i++)if(base[i]<n)x[base[i]]=Math.max(0,tab[i][nT]);
        double z=max?tab[m][nT]:-tab[m][nT];double[]res=new double[n+2];System.arraycopy(x,0,res,0,n);res[n]=z;res[n+1]=it;return res;
    }
    private double[] branchAndBound(double[]cO,double[][]AO,double[]bO,String[]ops,boolean max,int n) throws RemoteException {
        int m=AO.length;double bestZ=max?Double.NEGATIVE_INFINITY:Double.POSITIVE_INFINITY;double[]bestX=null;
        Deque<double[][]>stack=new ArrayDeque<>();double[]lb0=new double[n],ub0=new double[n];Arrays.fill(ub0,Double.POSITIVE_INFINITY);stack.push(new double[][]{lb0,ub0});int nodes=0;
        while(!stack.isEmpty()&&nodes<10000){double[][]bd=stack.pop();nodes++;double[]lb=bd[0],ub=bd[1];List<double[]>eA=new ArrayList<>();List<Double>eB=new ArrayList<>();List<String>eO=new ArrayList<>();for(int j=0;j<n;j++){if(lb[j]>1e-9){double[]r=new double[n];r[j]=1;eA.add(r);eB.add(lb[j]);eO.add(">=");}if(!Double.isInfinite(ub[j])){double[]r=new double[n];r[j]=1;eA.add(r);eB.add(ub[j]);eO.add("<=");}}
        int mN=m+eA.size();double[][]AN=new double[mN][n];double[]bN=new double[mN];String[]opN=new String[mN];for(int i=0;i<m;i++){AN[i]=AO[i];bN[i]=bO[i];opN[i]=ops[i];}for(int i=0;i<eA.size();i++){AN[m+i]=eA.get(i);bN[m+i]=eB.get(i);opN[m+i]=eO.get(i);}
        double[]sol;try{sol=solveLP(cO,AN,bN,opN,max,n);}catch(RemoteException e){continue;}double z=sol[n];if(max&&z<=bestZ+1e-9)continue;if(!max&&z>=bestZ-1e-9)continue;
        int brV=-1;double mfr=1e-6;for(int j=0;j<n;j++){double fr=Math.abs(sol[j]-Math.round(sol[j]));if(fr>mfr){mfr=fr;brV=j;}}
        if(brV==-1){bestZ=z;bestX=Arrays.copyOf(sol,n);}else{double v=sol[brV];double[]lb1=lb.clone(),ub1=ub.clone();ub1[brV]=Math.min(ub[brV],Math.floor(v+1e-9));stack.push(new double[][]{lb1,ub1});double[]lb2=lb.clone(),ub2=ub.clone();lb2[brV]=Math.max(lb[brV],Math.ceil(v-1e-9));stack.push(new double[][]{lb2,ub2});}}
        if(bestX==null)throw new RemoteException("Aucune solution entière après "+nodes+" nœuds.");
        double[]res=new double[n+3];System.arraycopy(bestX,0,res,0,n);res[n]=bestZ;res[n+1]=1;res[n+2]=nodes;return res;
    }

    // ════════════════════════════════════════════════════════════════════════
    // ANALYSE DE FONCTIONS
    // ════════════════════════════════════════════════════════════════════════
    private double evalAt(String expr, double x) {
        try { return new FuncParser(expr, x).parse(); } catch(Exception e) { return Double.NaN; }
    }

    public double[] evalFunction(String expr, double xMin, double xMax, int n) throws RemoteException {
        if(n<2) throw new RemoteException("n doit être ≥ 2");
        double[]y=new double[n]; double step=(xMax-xMin)/(n-1);
        for(int i=0;i<n;i++) y[i]=evalAt(expr,xMin+i*step);
        return y;
    }

    public double[] evalDerivativeArray(String expr, double xMin, double xMax, int n, int order) throws RemoteException {
        if(n<2) throw new RemoteException("n doit être ≥ 2");
        if(order<1||order>2) throw new RemoteException("Ordre doit être 1 ou 2");
        double[]res=new double[n]; double step=(xMax-xMin)/(n-1), h=1e-5;
        for(int i=0;i<n;i++){
            double x=xMin+i*step;
            if(order==1) res[i]=(evalAt(expr,x+h)-evalAt(expr,x-h))/(2*h);
            else         res[i]=(evalAt(expr,x+h)-2*evalAt(expr,x)+evalAt(expr,x-h))/(h*h);
        }
        return res;
    }

    public double derivative(String expr, double x, int order) throws RemoteException {
        if(order<1||order>2) throw new RemoteException("Ordre doit être 1 ou 2");
        double h=1e-5, res;
        if(order==1) res=(evalAt(expr,x+h)-evalAt(expr,x-h))/(2*h);
        else         res=(evalAt(expr,x+h)-2*evalAt(expr,x)+evalAt(expr,x-h))/(h*h);
        if(Double.isNaN(res)) throw new RemoteException("Dérivée indéfinie en x="+x);
        return res;
    }

    public double[] findZeros(String expr, double xMin, double xMax) throws RemoteException {
        int scan=3000; double step=(xMax-xMin)/scan;
        List<Double>zeros=new ArrayList<>();
        for(int i=0;i<scan;i++){
            double xa=xMin+i*step, xb=xa+step;
            double fa=evalAt(expr,xa), fb=evalAt(expr,xb);
            if(Double.isNaN(fa)||Double.isNaN(fb)) continue;
            if(Math.abs(fa)<1e-12){if(!isDup(zeros,xa,1e-8)&&zeros.size()<60)zeros.add(xa);continue;}
            if(fa*fb<0){
                double lo=xa,hi=xb,flo=fa;
                for(int k=0;k<60;k++){double mid=(lo+hi)/2,fm=evalAt(expr,mid);if(Double.isNaN(fm))break;if(Math.abs(fm)<1e-14){lo=mid;break;}if(flo*fm<0)hi=mid;else{lo=mid;flo=fm;}}
                double z=(lo+hi)/2;if(!isDup(zeros,z,1e-8)&&zeros.size()<60)zeros.add(z);
            }
        }
        double[]res=new double[zeros.size()];for(int i=0;i<zeros.size();i++)res[i]=zeros.get(i);return res;
    }

    public double[][] findExtrema(String expr, double xMin, double xMax) throws RemoteException {
        int scan=2000; double step=(xMax-xMin)/scan;
        List<double[]>ext=new ArrayList<>(); double h=1e-5;
        double dPrev=(evalAt(expr,xMin+h)-evalAt(expr,xMin-h))/(2*h);
        for(int i=1;i<=scan&&ext.size()<30;i++){
            double xi=xMin+i*step;
            double dCurr=(evalAt(expr,xi+h)-evalAt(expr,xi-h))/(2*h);
            if(Double.isNaN(dPrev)||Double.isNaN(dCurr)){dPrev=dCurr;continue;}
            if(dPrev*dCurr<0){
                double lo=xi-step,hi=xi,dLo=dPrev;
                for(int k=0;k<40;k++){double mid=(lo+hi)/2,dm=(evalAt(expr,mid+h)-evalAt(expr,mid-h))/(2*h);if(Double.isNaN(dm))break;if(Math.abs(dm)<1e-12){lo=mid;break;}if(dLo*dm<0)hi=mid;else{lo=mid;dLo=dm;}}
                double xEx=(lo+hi)/2, yEx=evalAt(expr,xEx);
                double d2=(evalAt(expr,xEx+h)-2*evalAt(expr,xEx)+evalAt(expr,xEx-h))/(h*h);
                if(!Double.isNaN(yEx)) ext.add(new double[]{xEx,yEx,d2<=0?1:-1});
            }
            dPrev=dCurr;
        }
        double[][]res=new double[ext.size()][];for(int i=0;i<ext.size();i++)res[i]=ext.get(i);return res;
    }

    public double integrate(String expr, double a, double b, int panels) throws RemoteException {
        if(panels<2)panels=1000; if(panels%2!=0)panels++;
        double h=(b-a)/panels, fa=evalAt(expr,a), fb=evalAt(expr,b);
        if(Double.isNaN(fa)||Double.isNaN(fb)) throw new RemoteException("f non définie aux bornes.");
        double sum=fa+fb;
        for(int i=1;i<panels;i++){double fi=evalAt(expr,a+i*h);if(!Double.isNaN(fi))sum+=fi*(i%2==0?2:4);}
        return sum*h/3.0;
    }

    // ── Asymptotes verticales ─────────────────────────────────────────────
    public double[] findVerticalAsymptotes(String expr, double xMin, double xMax) throws RemoteException {
        int scan=6000; double step=(xMax-xMin)/scan;
        List<Double>asym=new ArrayList<>();
        double prev=evalAt(expr,xMin);
        for(int i=1;i<=scan;i++){
            double xi=xMin+i*step, curr=evalAt(expr,xi);
            boolean prevInf=Double.isInfinite(prev)||Double.isNaN(prev);
            boolean currInf=Double.isInfinite(curr)||Double.isNaN(curr);
            if(currInf||prevInf){
                // Refine: binary-search the discontinuity
                double lo=xi-step, hi=xi;
                for(int k=0;k<30;k++){
                    double mid=(lo+hi)/2, fm=evalAt(expr,mid);
                    if(Double.isInfinite(fm)||Double.isNaN(fm)) hi=mid; else lo=mid;
                }
                double xa=(lo+hi)/2;
                if(!isDup(asym,xa,step*3)&&asym.size()<20) asym.add(xa);
            } else if(!Double.isNaN(prev)&&!Double.isNaN(curr)) {
                // Large sign-change jump without going through zero → vertical asymptote
                boolean largeJump=Math.abs(curr-prev)>1e5
                    &&Math.abs(curr)>1e4&&Math.abs(prev)>1e4&&curr*prev<0;
                if(largeJump){
                    double xa=(xi-step+xi)/2;
                    if(!isDup(asym,xa,step*3)&&asym.size()<20) asym.add(xa);
                }
            }
            prev=curr;
        }
        double[]res=new double[asym.size()];for(int i=0;i<asym.size();i++)res[i]=asym.get(i);
        Arrays.sort(res); return res;
    }

    // ── Asymptotes horizontales ───────────────────────────────────────────
    public double[] findHorizontalAsymptotes(String expr, double xMin, double xMax) throws RemoteException {
        double range=Math.abs(xMax-xMin);
        List<Double>result=new ArrayList<>();

        // Right: x → +∞
        double rLim=detectLimit(expr, new double[]{
            xMax+range, xMax+range*10, xMax+range*100, xMax+range*1000, xMax+range*1e5});
        if(!Double.isNaN(rLim)&&!Double.isInfinite(rLim)) result.add(rLim);

        // Left: x → -∞
        double lLim=detectLimit(expr, new double[]{
            xMin-range, xMin-range*10, xMin-range*100, xMin-range*1000, xMin-range*1e5});
        if(!Double.isNaN(lLim)&&!Double.isInfinite(lLim)){
            boolean dup=false; for(double v:result) if(Math.abs(v-lLim)<1e-4){dup=true;break;}
            if(!dup) result.add(lLim);
        }
        double[]res=new double[result.size()];for(int i=0;i<result.size();i++)res[i]=result.get(i);return res;
    }

    private double detectLimit(String expr, double[] xVals) {
        double[] fv=new double[xVals.length];
        for(int i=0;i<xVals.length;i++){fv[i]=evalAt(expr,xVals[i]);if(Double.isNaN(fv[i])||Double.isInfinite(fv[i]))return Double.NaN;}
        double last=fv[fv.length-1];
        for(double v:fv) if(Math.abs(v-last)>Math.max(0.05,Math.abs(last)*0.02)) return Double.NaN;
        return last;
    }

    private boolean isDup(List<Double>list, double val, double tol){for(double v:list)if(Math.abs(v-val)<tol)return true;return false;}

    // ════════════════════════════════════════════════════════════════════════
    // PARSEUR SERVER-SIDE  f(x)
    // ════════════════════════════════════════════════════════════════════════
    private static class FuncParser {
        final String s; final double x; int pos=0;
        FuncParser(String raw,double x){this.s=raw.replaceAll("\\s+","");this.x=x;}
        double parse() throws Exception { double r=expr(); if(pos<s.length()) throw new Exception("Char inattendu '"+s.charAt(pos)+"'"); return r; }
        double expr() throws Exception { double r=term(); while(pos<s.length()&&(s.charAt(pos)=='+'||s.charAt(pos)=='-')){char op=s.charAt(pos++);r=op=='+'?r+term():r-term();} return r; }
        double term() throws Exception { double r=pw(); while(pos<s.length()&&(s.charAt(pos)=='*'||s.charAt(pos)=='/')){char op=s.charAt(pos++);double t=pw();if(op=='/'&&Math.abs(t)<1e-300)return t<0?Double.NEGATIVE_INFINITY:Double.POSITIVE_INFINITY;r=op=='*'?r*t:r/t;} return r; }
        double pw() throws Exception { double b=un(); if(pos<s.length()&&s.charAt(pos)=='^'){pos++;return Math.pow(b,pw());} return b; }
        double un() throws Exception { if(pos<s.length()&&s.charAt(pos)=='-'){pos++;return-fact();} if(pos<s.length()&&s.charAt(pos)=='+')pos++; return fact(); }
        double fact() throws Exception {
            if(pos>=s.length()) throw new Exception("Expression incomplète");
            if(s.charAt(pos)=='('){pos++;double r=expr();if(pos>=s.length()||s.charAt(pos)!=')')throw new Exception("')' manquante");pos++;return r;}
            for(String fn:new String[]{"sinh","cosh","tanh","asin","acos","atan","sqrt","cbrt","exp","abs","log10","log","ln","sin","cos","tan","floor","ceil","round","sgn","sign"}){
                if(s.startsWith(fn,pos)){int nx=pos+fn.length();if(nx<s.length()&&s.charAt(nx)=='('){pos=nx+1;double a=expr();if(pos>=s.length()||s.charAt(pos)!=')')throw new Exception("')' après "+fn);pos++;switch(fn){case"sin":return Math.sin(a);case"cos":return Math.cos(a);case"tan":return Math.tan(a);case"asin":return Math.asin(a);case"acos":return Math.acos(a);case"atan":return Math.atan(a);case"sinh":return Math.sinh(a);case"cosh":return Math.cosh(a);case"tanh":return Math.tanh(a);case"sqrt":return a<0?Double.NaN:Math.sqrt(a);case"cbrt":return Math.cbrt(a);case"exp":return Math.exp(a);case"abs":return Math.abs(a);case"log":case"log10":return a<=0?Double.NaN:Math.log10(a);case"ln":return a<=0?Double.NaN:Math.log(a);case"floor":return Math.floor(a);case"ceil":return Math.ceil(a);case"round":return(double)Math.round(a);case"sgn":case"sign":return Math.signum(a);default:throw new Exception("Fn inconnue: "+fn);}}}}
            if(s.startsWith("pi",pos)&&(pos+2>=s.length()||!Character.isLetterOrDigit(s.charAt(pos+2)))){pos+=2;return Math.PI;}
            if(s.startsWith("inf",pos)){pos+=3;return Double.POSITIVE_INFINITY;}
            if(s.charAt(pos)=='e'&&(pos+1>=s.length()||!Character.isLetter(s.charAt(pos+1)))){pos++;return Math.E;}
            if(s.charAt(pos)=='x'){pos++;return x;}
            int st=pos; while(pos<s.length()&&(Character.isDigit(s.charAt(pos))||s.charAt(pos)=='.'))pos++;
            if(pos==st)throw new Exception("Symbole inattendu: '"+s.charAt(pos)+"'");
            return Double.parseDouble(s.substring(st,pos));
        }
    }
}
