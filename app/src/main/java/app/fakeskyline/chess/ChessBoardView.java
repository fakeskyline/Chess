package app.fakeskyline.chess;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;
import java.util.*;

public class ChessBoardView extends View {
    public interface Listener { void moved(String from,String to); }
    private char[][] b=new char[8][8]; private boolean white=true; private int selected=-1; private final ArrayList<Integer> targets=new ArrayList<>(); private Listener listener;
    private final Paint p=new Paint(3); private int theme=0; private final String files="abcdefgh";
    public ChessBoardView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
    public void setListener(Listener l){listener=l;}
    public static char[][] initial(){return new char[][]{{'r','n','b','q','k','b','n','r'},{'p','p','p','p','p','p','p','p'},{0,0,0,0,0,0,0,0},{0,0,0,0,0,0,0,0},{0,0,0,0,0,0,0,0},{0,0,0,0,0,0,0,0},{'P','P','P','P','P','P','P','P'},{'R','N','B','Q','K','B','N','R'}};}
    public void setPosition(char[][] pos){for(int r=0;r<8;r++)b[r]=pos[r].clone();white=true;selected=-1;targets.clear();invalidate();}
    public boolean whiteTurn(){return white;}
    private boolean isWhite(char c){return Character.isUpperCase(c);}
    private boolean inside(int r,int c){return r>=0&&r<8&&c>=0&&c<8;}
    private boolean enemy(int r,int c,boolean w){return b[r][c]!=0&&isWhite(b[r][c])!=w;}
    private boolean clearPath(int r,int c,int dr,int dc){r+=dr;c+=dc;while(inside(r,c)){if(b[r][c]!=0)return false;r+=dr;c+=dc;}return true;}
    private boolean attacks(int r,int c,int tr,int tc,char piece){
        int dr=tr-r,dc=tc-c;boolean w=isWhite(piece);char q=Character.toLowerCase(piece);
        switch(q){case 'p':return Math.abs(dc)==1&&dr==(w?-1:1);case 'n':return Math.abs(dr)*Math.abs(dc)==2;case 'k':return Math.max(Math.abs(dr),Math.abs(dc))==1;case 'b':if(Math.abs(dr)!=Math.abs(dc))return false;return clearPath(r,c,Integer.signum(dr),Integer.signum(dc));case 'r':if(dr!=0&&dc!=0)return false;return clearPath(r,c,Integer.signum(dr),Integer.signum(dc));case 'q':if(dr!=0&&dc!=0&&Math.abs(dr)!=Math.abs(dc))return false;return clearPath(r,c,Integer.signum(dr),Integer.signum(dc));}return false;
    }
    private boolean attacked(int r,int c,boolean byWhite){for(int y=0;y<8;y++)for(int x=0;x<8;x++)if(b[y][x]!=0&&isWhite(b[y][x])==byWhite&&attacks(y,x,r,c,b[y][x]))return true;return false;}
    private int[] king(boolean w){char k=w?'K':'k';for(int r=0;r<8;r++)for(int c=0;c<8;c++)if(b[r][c]==k)return new int[]{r,c};return new int[]{-1,-1};}
    private boolean inCheck(boolean w){int[] k=king(w);return k[0]<0||attacked(k[0],k[1],!w);}
    private boolean pseudo(int fr,int fc,int tr,int tc){
        if(!inside(tr,tc)||b[fr][fc]==0||((b[tr][tc]!=0)&&isWhite(b[fr][fc])==isWhite(b[tr][tc])))return false;
        char z=Character.toLowerCase(b[fr][fc]);int dr=tr-fr,dc=tc-fc;boolean w=isWhite(b[fr][fc]);
        switch(z){
            case 'p':int d=w?-1:1,start=w?6:1;if(dc==0&&b[tr][tc]==0&&(dr==d||(fr==start&&dr==2*d&&b[fr+d][fc]==0)))return true;return Math.abs(dc)==1&&dr==d&&enemy(tr,tc,w);
            case 'n':return Math.abs(dr)*Math.abs(dc)==2;
            case 'k':return Math.max(Math.abs(dr),Math.abs(dc))==1;
            case 'b':return Math.abs(dr)==Math.abs(dc)&&clearPath(fr,fc,Integer.signum(dr),Integer.signum(dc));
            case 'r':return (dr==0||dc==0)&&clearPath(fr,fc,Integer.signum(dr),Integer.signum(dc));
            case 'q':return (dr==0||dc==0||Math.abs(dr)==Math.abs(dc))&&clearPath(fr,fc,Integer.signum(dr),Integer.signum(dc));
        }return false;
    }
    private boolean legal(int fr,int fc,int tr,int tc){if(!pseudo(fr,fc,tr,tc))return false;char a=b[fr][fc],z=b[tr][tc];b[tr][tc]=a;b[fr][fc]=0;boolean ok=!inCheck(isWhite(a));b[fr][fc]=a;b[tr][tc]=z;return ok;}
    public boolean move(String from,String to){int fc=from.charAt(0)-97,fr=8-(from.charAt(1)-48),tc=to.charAt(0)-97,tr=8-(to.charAt(1)-48);if(!inside(fr,fc)||!inside(tr,tc)||!legal(fr,fc,tr,tc)||isWhite(b[fr][fc])!=white)return false;char a=b[fr][fc];b[tr][tc]=a;b[fr][fc]=0;if(a=='P'&&tr==0)b[tr][tc]='Q';if(a=='p'&&tr==7)b[tr][tc]='q';white=!white;selected=-1;targets.clear();invalidate();return true;}
    public boolean isCheck(){return inCheck(white);}
    public boolean isCheckmate(){return inCheck(white)&&!hasMove(white);}
    public boolean isStalemate(){return !inCheck(white)&&!hasMove(white);}
    private boolean hasMove(boolean w){for(int r=0;r<8;r++)for(int c=0;c<8;c++)if(b[r][c]!=0&&isWhite(b[r][c])==w)for(int y=0;y<8;y++)for(int x=0;x<8;x++)if(legal(r,c,y,x))return true;return false;}
    private String square(int r,int c){return ""+files.charAt(c)+(8-r);}
    private int color(int v){return v;}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float size=Math.min(getWidth(),getHeight()),cell=size/8f,left=(getWidth()-size)/2f,top=(getHeight()-size)/2f;int[] light={Color.rgb(238,238,210),Color.rgb(240,217,181),Color.rgb(222,227,230),Color.rgb(228,228,228)},dark={Color.rgb(118,150,86),Color.rgb(181,136,99),Color.rgb(140,162,173),Color.rgb(155,155,155)};int th=getContext().getSharedPreferences("Chess",0).getInt("board",0);for(int r=0;r<8;r++)for(int x=0;x<8;x++){float l=left+x*cell,t=top+r*cell;p.setColor(((r+x)&1)==0?light[Math.min(th,3)]:dark[Math.min(th,3)]);c.drawRect(l,t,l+cell,t+cell,p);int idx=r*8+x;if(idx==selected){p.setColor(0x6699cc33);c.drawRect(l,t,l+cell,t+cell,p);}if(targets.contains(idx)){p.setColor(0x55333333);c.drawCircle(l+cell/2,t+cell/2,cell*.12f,p);}char z=b[r][x];if(z!=0){p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("serif",Typeface.NORMAL));p.setTextSize(cell*.78f);p.setColor(Character.isUpperCase(z)?Color.WHITE:Color.rgb(35,35,38));p.setShadowLayer(1.5f,0,1,Character.isUpperCase(z)?Color.DKGRAY:Color.LTGRAY);String glyph="";switch(Character.toLowerCase(z)){case 'k':glyph="♚";break;case 'q':glyph="♛";break;case 'r':glyph="♜";break;case 'b':glyph="♝";break;case 'n':glyph="♞";break;case 'p':glyph="♟";break;}c.drawText(glyph,l+cell/2,t+cell*.79f,p);p.clearShadowLayer();}}}
    @Override public boolean onTouchEvent(MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_UP)return true;float size=Math.min(getWidth(),getHeight()),cell=size/8f,left=(getWidth()-size)/2f,top=(getHeight()-size)/2f;int x=(int)((e.getX()-left)/cell),r=(int)((e.getY()-top)/cell);if(!inside(r,x))return true;int idx=r*8+x;if(selected<0){if(b[r][x]!=0&&isWhite(b[r][x])==white){selected=idx;targets.clear();for(int y=0;y<8;y++)for(int xx=0;xx<8;xx++)if(legal(r,x,y,xx))targets.add(y*8+xx);}}else{int sr=selected/8,sc=selected%8;if(sr==r&&sc==x){selected=-1;targets.clear();}else if(targets.contains(idx)){String f=square(sr,sc),t=square(r,x);if(listener!=null)listener.moved(f,t);selected=-1;targets.clear();}else if(b[r][x]!=0&&isWhite(b[r][x])==white){selected=idx;targets.clear();for(int y=0;y<8;y++)for(int xx=0;xx<8;xx++)if(legal(r,x,y,xx))targets.add(y*8+xx);}else{selected=-1;targets.clear();}}invalidate();return true;}
}
