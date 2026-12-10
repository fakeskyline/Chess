package app.fakeskyline.chess;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.Typeface;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout root;
    private ChessBoardView boardView;
    private TextView status, whiteClock, blackClock, moveList;
    private final Handler handler = new Handler();
    private long whiteMs=300000, blackMs=300000, lastTick=0;
    private boolean running=false, gameOver=false;
    private int minutes=5, increment=0;
    private final ArrayList<String> history = new ArrayList<>();
    private final ArrayList<String> savedGames = new ArrayList<>();
    private final int bg=Color.rgb(244,243,239), surface=Color.WHITE, ink=Color.rgb(31,32,35), muted=Color.rgb(109,110,115), green=Color.rgb(63,125,82);
    private Runnable ticker = new Runnable(){ public void run(){ tick(); handler.postDelayed(this,100); }};

    @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR); showMenu();}
    private TextView text(String s,int size,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(ink);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(18),dp(14),dp(18),dp(18));l.setBackgroundColor(bg);return l;}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private void base(){root=column();ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.addView(root);setContentView(sc);}
    private void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private Button button(String s,Runnable action,boolean primary){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(15);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setTextColor(primary?Color.WHITE:ink);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(primary?green:surface));b.setElevation(dp(1));b.setOnClickListener(v->action.run());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(50));p.bottomMargin=dp(10);root.addView(b,p);return b;}
    private void title(String s){TextView t=text(s,26,true);t.setGravity(Gravity.CENTER);root.addView(t,new LinearLayout.LayoutParams(-1,dp(58)));}
    private void showMenu(){stopClock();base();gap(root,34);title("♞  C H E S S");TextView sub=text("Шахматы против реальных людей",14,false);sub.setTextColor(muted);sub.setGravity(Gravity.CENTER);root.addView(sub);gap(root,30);
        button("Новая партия",()->showTime(),true);
        button("Онлайн-игра",()->new AlertDialog.Builder(this).setTitle("Онлайн-игра").setMessage("Сетевой модуль ещё не перенесён в нативную Java-версию. Сейчас доступна локальная партия на одном устройстве.").setPositiveButton("Понятно",null).show(),false);
        button("История партий",()->showHistory(),false);button("Настройки",()->showSettings(),false);button("Правила шахмат",()->showRules(),false);
        gap(root,24);TextView foot=text("CHESS · Native Android · Java",12,false);foot.setTextColor(muted);foot.setGravity(Gravity.CENTER);root.addView(foot);}
    private void showTime(){base();title("Контроль времени");TextView info=text("Выбери длительность партии",14,false);info.setTextColor(muted);root.addView(info);gap(root,16);
        int[] vals={1,3,5,10,15,30};for(int i=0;i<vals.length;i+=2){LinearLayout row=new LinearLayout(this);for(int j=i;j<Math.min(i+2,vals.length);j++){final int m=vals[j];Button b=new Button(this);b.setText(m+" мин");b.setAllCaps(false);b.setTextSize(17);b.setOnClickListener(v->{minutes=m;startGame();});LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(62),1);p.setMargins(dp(4),dp(4),dp(4),dp(4));row.addView(b,p);}root.addView(row);}
        gap(root,18);button("Назад",()->showMenu(),false);}
    private void startGame(){whiteMs=blackMs=minutes*60000L;history.clear();gameOver=false;running=true;lastTick=System.currentTimeMillis();showGame();handler.removeCallbacks(ticker);handler.post(ticker);}
    private String clock(long ms){long s=Math.max(0,ms/1000);return String.format(Locale.US,"%d:%02d",s/60,s%60);}
    private void showGame(){base();LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);TextView back=text("‹",34,true);back.setOnClickListener(v->confirmExit());bar.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));TextView heading=text("Партия",20,true);bar.addView(heading);root.addView(bar);
        blackClock=text("ЧЁРНЫЕ     "+clock(blackMs),17,true);blackClock.setGravity(Gravity.CENTER);blackClock.setBackgroundColor(surface);root.addView(blackClock,new LinearLayout.LayoutParams(-1,dp(48)));gap(root,10);
        boardView=new ChessBoardView(this);boardView.setPosition(ChessBoardView.initial());root.addView(boardView,new LinearLayout.LayoutParams(-1,-2));boardView.setListener((from,to)->onMove(from,to));gap(root,10);
        whiteClock=text("БЕЛЫЕ     "+clock(whiteMs),17,true);whiteClock.setGravity(Gravity.CENTER);whiteClock.setBackgroundColor(surface);root.addView(whiteClock,new LinearLayout.LayoutParams(-1,dp(48)));
        gap(root,10);status=text("Ход белых",14,false);status.setTextColor(muted);root.addView(status);gap(root,8);
        moveList=text("Ходы появятся здесь",13,false);moveList.setTextColor(muted);root.addView(moveList);
        gap(root,14);button("Предложить ничью",()->Toast.makeText(this,"Локальная партия: ничья по соглашению игроков",Toast.LENGTH_SHORT).show(),false);button("Сдаться",()->finishGame("Партия завершена: белые/чёрные сдались"),false);}
    private void onMove(String from,String to){if(gameOver)return;String side=boardView.whiteTurn()?"Белые":"Чёрные";if(!boardView.move(from,to)){Toast.makeText(this,"Недопустимый ход",Toast.LENGTH_SHORT).show();return;}history.add((history.size()/2+1)+(history.size()%2==0?". ":"... ")+from+"–"+to);moveList.setText(android.text.TextUtils.join("   ",history));if(boardView.whiteTurn())status.setText("Ход белых");else status.setText("Ход чёрных");if(boardView.isCheckmate()){finishGame("Мат! "+(boardView.whiteTurn()?"Чёрные":"Белые")+" победили");}else if(boardView.isStalemate()){finishGame("Пат — ничья");}else if(boardView.isCheck()){status.setText(status.getText()+" · Шах");}}
    private void tick(){if(!running||gameOver)return;long now=System.currentTimeMillis(),d=now-lastTick;lastTick=now;if(boardView!=null){if(boardView.whiteTurn())whiteMs-=d;else blackMs-=d;whiteClock.setText("БЕЛЫЕ     "+clock(whiteMs));blackClock.setText("ЧЁРНЫЕ     "+clock(blackMs));if(whiteMs<=0||blackMs<=0)finishGame("Время вышло — партия завершена");} }
    private void stopClock(){running=false;handler.removeCallbacks(ticker);}
    private void finishGame(String result){if(gameOver)return;gameOver=true;stopClock();savedGames.add(0,new SimpleDateFormat("dd.MM.yyyy HH:mm",Locale.getDefault()).format(new Date())+" · "+result+" · "+history.size()+" ходов");new AlertDialog.Builder(this).setTitle("Результат").setMessage(result).setPositiveButton("В меню",(d,w)->showMenu()).setNegativeButton("Остаться",null).show();}
    private void confirmExit(){new AlertDialog.Builder(this).setTitle("Завершить партию?").setMessage("Текущая партия будет прервана.").setNegativeButton("Продолжить",null).setPositiveButton("В меню",(d,w)->showMenu()).show();}
    private void showHistory(){base();title("История партий");if(savedGames.isEmpty()){TextView t=text("Завершённых партий пока нет.",14,false);root.addView(t);}else for(String s:savedGames){TextView t=text(s,14,false);t.setPadding(dp(12),dp(16),dp(12),dp(16));t.setBackgroundColor(surface);root.addView(t);}gap(root,18);button("Назад",()->showMenu(),false);}
    private void showSettings(){base();title("Настройки");TextView t=text("Оформление доски",15,true);root.addView(t);String[] boards={"Классическая","Деревянная","Синяя","Серая"};final int[] selected={0};Spinner sp=new Spinner(this);sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,boards));root.addView(sp);sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?>a){}public void onItemSelected(android.widget.AdapterView<?>a,View v,int p,long id){selected[0]=p;if(boardView!=null)boardView.invalidate();getPreferences(0).edit().putInt("board",p).apply();}});gap(root,12);Switch dark=new Switch(this);dark.setText("Тёмная тема");dark.setTextSize(16);dark.setChecked(getPreferences(0).getBoolean("dark",false));dark.setOnCheckedChangeListener((v,c)->{getPreferences(0).edit().putBoolean("dark",c).apply();Toast.makeText(this,"Тема применится после перезапуска экрана",Toast.LENGTH_SHORT).show();});root.addView(dark);gap(root,18);button("Назад",()->showMenu(),false);}
    private void showRules(){base();title("Правила");String rules="Цель игры — поставить мат королю соперника.\n\nПешка ходит вперёд на одну клетку (с начальной позиции может на две), бьёт по диагонали.\n\nКонь ходит буквой «Г». Слон — по диагонали. Ладья — по вертикали и горизонтали. Ферзь сочетает ходы ладьи и слона. Король ходит на одну клетку.\n\nНельзя оставлять своего короля под шахом. Пат — ничья. Специальные ходы: рокировка, взятие на проходе и превращение пешки.";TextView t=text(rules,15,false);t.setLineSpacing(dp(5),1);root.addView(t);gap(root,18);button("Назад",()->showMenu(),false);}
    @Override public void onBackPressed(){if(boardView!=null&&!gameOver)confirmExit();else showMenu();}
}
