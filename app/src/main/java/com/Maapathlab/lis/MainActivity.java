package com.maapathlab.lis;

import android.app.*;
import android.os.*;
import android.content.*;
import android.database.*;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import androidx.core.content.FileProvider;
import androidx.documentfile.provider.DocumentFile;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private PatientDb db;
    private LinearLayout root, content, nav;
    private int purple=Color.rgb(112,75,166), ink=Color.rgb(43,39,53), muted=Color.rgb(112,106,124), bg=Color.rgb(247,245,251);
    private long currentPatient=-1;
    private final ArrayList<Long> selectedTests=new ArrayList<>();
    private static final int PICK_SIGNATURE=41, PICK_REPORT_FOLDER=42;

    @Override public void onCreate(Bundle b){super.onCreate(b);db=new PatientDb(this);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(Color.WHITE);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);showHome();}

    private int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+0.5f);}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.BOLD));else t.setTypeface(android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.NORMAL));return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void base(String title,int active){
        root=column();root.setBackgroundColor(bg);setContentView(root);
        LinearLayout header=row();header.setPadding(dp(18),dp(16),dp(18),dp(12));header.setBackgroundColor(Color.WHITE);
        TextView brand=text("Maa PathLab",21,purple,true);header.addView(brand,new LinearLayout.LayoutParams(0,dp(32),1));
        TextView ttl=text(title,13,muted,false);header.addView(ttl);root.addView(header);
        ScrollView sc=new ScrollView(this);content=column();content.setPadding(dp(16),dp(14),dp(16),dp(18));sc.addView(content);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        nav=row();nav.setBackgroundColor(Color.WHITE);nav.setPadding(dp(4),dp(7),dp(4),dp(7));
        String[] labels={"Home","Console","History","Lab Profile"};String[] icons={"⌂","✚","◷","⚙"};
        for(int i=0;i<labels.length;i++){final int ix=i;LinearLayout item=column();item.setGravity(Gravity.CENTER);TextView ic=text(icons[i],20,active==i?purple:muted,true);TextView tx=text(labels[i],10,active==i?purple:muted,active==i);item.addView(ic);item.addView(tx);item.setPadding(0,dp(2),0,dp(2));item.setOnClickListener(v->{if(ix==0)showHome();if(ix==1)showConsole();if(ix==2)showHistory();if(ix==3)showProfile();});nav.addView(item,new LinearLayout.LayoutParams(0,dp(52),1));}
        root.addView(nav);
    }
    private TextView heading(String s){TextView t=text(s,18,ink,true);t.setPadding(0,dp(8),0,dp(10));content.addView(t);return t;}
    private TextView body(String s){TextView t=text(s,13,muted,false);t.setPadding(0,dp(3),0,dp(5));content.addView(t);return t;}
    private Button button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(purple));b.setOnClickListener(v->r.run());return b;}
    private EditText edit(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(14);e.setHint(hint);e.setPadding(dp(12),dp(8),dp(12),dp(8));e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(210,202,224)));return e;}
    private void card(View v){LinearLayout box=column();box.setBackgroundColor(Color.WHITE);box.setPadding(dp(14),dp(12),dp(14),dp(12));box.addView(v);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(10);content.addView(box,p);}
    private void showHome(){
        base("Dashboard",0);heading("Good day 👋");body("Offline laboratory workspace");
        LinearLayout stats=row();stats.addView(stat("Patients","Today"));stats.addView(stat("Reports","Local"));card(stats);
        content.addView(button("＋  Register New Patient",()->patientDialog()));
        content.addView(button("Open Pathology Console",()->showConsole()));
        content.addView(button("Search Patient History",()->showHistory()));
        body("All records are stored on this device. Export regular backups to protect your data.");
    }
    private View stat(String a,String b){LinearLayout l=column();TextView x=text(a,17,purple,true),y=text(b,11,muted,false);l.addView(x);l.addView(y);l.setPadding(dp(10),dp(8),dp(10),dp(8));return l;}
    private void showConsole(){
        base("Pathology Console",1);heading("Pathology Console");body("Register a patient, then add one or more tests.");
        content.addView(button("＋  New Patient Registration",()->patientDialog()));
        content.addView(button("Select Existing Patient",()->showHistory()));
        content.addView(button("Test Master / Reference Ranges",()->testMaster()));
        content.addView(button("CBC 3-Part Profile",()->{long id=findTest("CBC 3-Part");if(id>0)selectPatientForTest(id);}));
    }
    private long findTest(String name){Cursor c=db.tests();long id=-1;while(c.moveToNext())if(name.equals(c.getString(c.getColumnIndexOrThrow("name")))){id=c.getLong(0);break;}c.close();return id;}
    private void patientDialog(){
        LinearLayout form=column();EditText name=edit("Patient full name"),age=edit("Age (e.g. 32 years)"),mobile=edit("Mobile number"),doctor=edit("Referring doctor");
        Spinner gender=new Spinner(this);gender.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Male","Female","Other"}));
        form.addView(name);form.addView(age);form.addView(gender);form.addView(mobile);form.addView(doctor);
        new AlertDialog.Builder(this).setTitle("Patient Registration").setView(form).setNegativeButton("Cancel",null).setPositiveButton("Save & Add Tests",(d,w)->{
            if(name.getText().toString().trim().isEmpty()){toast("Patient name required");return;}
            long id=db.addPatient(name.getText().toString().trim(),age.getText().toString(),gender.getSelectedItem().toString(),mobile.getText().toString(),doctor.getText().toString());
            if(id>0){currentPatient=id;selectedTests.clear();chooseTests();}
            else toast("Could not save patient");
        }).show();
    }
    private void chooseTests(){
        Cursor c=db.tests();ArrayList<Long> ids=new ArrayList<>();ArrayList<String> names=new ArrayList<>();
        while(c.moveToNext()){ids.add(c.getLong(0));names.add(c.getString(1)+"  •  "+c.getString(2)+"  •  "+c.getString(3));}c.close();
        boolean[] checked=new boolean[names.size()];
        new AlertDialog.Builder(this).setTitle("Select multiple tests").setMultiChoiceItems(names.toArray(new String[0]),checked,(d,which,is)->{if(is)selectedTests.add(ids.get(which));else selectedTests.remove(ids.get(which));})
        .setNegativeButton("Cancel",null).setNeutralButton("Add Test", (d,w)->testMaster()).setPositiveButton("Enter Results",(d,w)->{
            if(selectedTests.isEmpty()){toast("Select at least one test");return;}showResultForms(0);
        }).show();
    }
    private void showResultForms(int index){
        if(index>=selectedTests.size()){showPatientReport(currentPatient);return;}
        long testId=selectedTests.get(index);Cursor t=db.test(testId);if(!t.moveToFirst()){t.close();return;}
        String testName=t.getString(t.getColumnIndexOrThrow("name")), paramsRaw=t.getString(t.getColumnIndexOrThrow("parameter")), unitsRaw=t.getString(t.getColumnIndexOrThrow("unit"));
        String[] params=paramsRaw.split("\\|",-1),units=unitsRaw.split("\\|",-1);
        Cursor p=db.patient(currentPatient);String gender="Male",age="";if(p.moveToFirst()){gender=p.getString(p.getColumnIndexOrThrow("gender"));age=p.getString(p.getColumnIndexOrThrow("age"));}p.close();
        String rangeColumn=gender.equals("Female")?"female_range":(age.toLowerCase(Locale.ROOT).contains("year")&&parseAge(age)<12?"child_range":"male_range");
        String[] ranges=t.getString(t.getColumnIndexOrThrow(rangeColumn)).split("\\|",-1);t.close();
        LinearLayout form=column();ArrayList<EditText> values=new ArrayList<>();ArrayList<EditText> rangeEdits=new ArrayList<>();
        TextView method=text("Manual result entry • Reference ranges are editable",12,muted,false);form.addView(method);
        for(int i=0;i<params.length;i++){
            TextView label=text(params[i],13,ink,true);form.addView(label);
            LinearLayout line=row();EditText val=edit("Result");EditText unit=edit(i<units.length?units[i]:"");unit.setEnabled(false);line.addView(val,new LinearLayout.LayoutParams(0,dp(48),1));line.addView(unit,new LinearLayout.LayoutParams(0,dp(48),1));form.addView(line);
            EditText range=edit("Reference range");range.setText(i<ranges.length?ranges[i]:"");form.addView(range);values.add(val);rangeEdits.add(range);
        }
        new AlertDialog.Builder(this).setTitle(testName+" ("+(index+1)+"/"+selectedTests.size()+")").setView(form).setCancelable(false).setNegativeButton("Cancel",null).setPositiveButton(index==selectedTests.size()-1?"Save & Preview":"Save & Next",(d,w)->{
            String[] vs=new String[params.length],us=new String[params.length],rs=new String[params.length];
            for(int i=0;i<params.length;i++){vs[i]=values.get(i).getText().toString();us[i]=i<units.length?units[i]:"";rs[i]=rangeEdits.get(i).getText().toString();}
            db.saveResults(currentPatient,testId,params,vs,us,rs);showResultForms(index+1);
        }).show();
    }
    private int parseAge(String a){try{return Integer.parseInt(a.replaceAll("[^0-9].*",""));}catch(Exception e){return 99;}}
    private void showPatientReport(long patientId){
        base("Patient Results",1);Cursor p=db.patient(patientId);if(!p.moveToFirst()){p.close();return;}
        String name=p.getString(p.getColumnIndexOrThrow("name")),code=p.getString(p.getColumnIndexOrThrow("patient_code"));
        body(name+"  •  "+code);body("Age/Sex: "+p.getString(p.getColumnIndexOrThrow("age"))+" / "+p.getString(p.getColumnIndexOrThrow("gender")));
        body("Ref. Doctor: "+p.getString(p.getColumnIndexOrThrow("doctor")));p.close();
        Cursor r=db.results(patientId);String last="";while(r.moveToNext()){
            String tn=r.getString(r.getColumnIndexOrThrow("test_name"));if(!tn.equals(last)){heading(tn);last=tn;}
            body(r.getString(r.getColumnIndexOrThrow("parameter"))+" : "+r.getString(r.getColumnIndexOrThrow("value"))+" "+r.getString(r.getColumnIndexOrThrow("unit"))+"   ("+r.getString(r.getColumnIndexOrThrow("ref_range"))+")  "+r.getString(r.getColumnIndexOrThrow("flag")));
        }r.close();
        content.addView(button("Generate PDF Report",()->generatePdf(patientId)));
        content.addView(button("Add More Tests",()->{currentPatient=patientId;selectedTests.clear();chooseTests();}));
    }
    private void showHistory(){
        base("Patient History",2);heading("Search Patient");EditText search=edit("Name / Patient ID / Mobile");content.addView(search);LinearLayout results=column();content.addView(results);
        Runnable load=()->{results.removeAllViews();Cursor c=db.patients(search.getText().toString());while(c.moveToNext()){
            long id=c.getLong(0);String nm=c.getString(c.getColumnIndexOrThrow("name")),code=c.getString(c.getColumnIndexOrThrow("patient_code")),dt=c.getString(c.getColumnIndexOrThrow("created"));
            Button b=new Button(this);b.setAllCaps(false);b.setText(nm+"  •  "+code+"\n"+dt);b.setOnClickListener(v->{currentPatient=id;showPatientReport(id);});results.addView(b);
        }c.close();};search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){load.run();}public void afterTextChanged(android.text.Editable e){}});load.run();
    }
    private void selectPatientForTest(long testId){showHistory();}
    private void testMaster(){
        base("Test Master",1);heading("Tests & Reference Ranges");body("Seeded tests can be used immediately. Add custom tests below.");
        content.addView(button("＋ Add Custom Test",()->customTestDialog()));
        Cursor c=db.tests();while(c.moveToNext()){final long id=c.getLong(0);String n=c.getString(1),cat=c.getString(2),m=c.getString(3);Button b=new Button(this);b.setAllCaps(false);b.setText(n+"  •  "+cat+"\n"+m);b.setOnClickListener(v->editTestDialog(id));content.addView(b);}c.close();
    }
    private void customTestDialog(){
        LinearLayout f=column();EditText n=edit("Test name"),cat=edit("Category"),method=edit("Method: Manual kit / Machine / Manual"),params=edit("Parameters separated by |"),unit=edit("Units separated by |"),mr=edit("Male reference ranges separated by |"),fr=edit("Female reference ranges separated by |"),cr=edit("Child reference ranges separated by |");
        for(EditText e:new EditText[]{n,cat,method,params,unit,mr,fr,cr})f.addView(e);
        new AlertDialog.Builder(this).setTitle("Add Test").setView(f).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{if(n.length()==0||params.length()==0){toast("Test name and parameter required");return;}db.addTest(n.getText().toString(),cat.getText().toString(),method.getText().toString(),params.getText().toString(),unit.getText().toString(),mr.getText().toString(),fr.getText().toString(),cr.getText().toString());testMaster();}).show();
    }
    private void editTestDialog(long id){
        Cursor c=db.test(id);if(!c.moveToFirst()){c.close();return;}
        LinearLayout f=column();EditText[] es=new EditText[8];String[] hints={"Test name","Category","Method","Parameters | separated","Units | separated","Male ranges | separated","Female ranges | separated","Child ranges | separated"};
        String[] vals={c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6),c.getString(7),c.getString(8)};c.close();
        for(int i=0;i<8;i++){es[i]=edit(hints[i]);es[i].setText(vals[i]);f.addView(es[i]);}
        new AlertDialog.Builder(this).setTitle("Edit Test / Reference Ranges").setView(f).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{db.addTest(es[0].getText().toString(),es[1].getText().toString(),es[2].getText().toString(),es[3].getText().toString(),es[4].getText().toString(),es[5].getText().toString(),es[6].getText().toString(),es[7].getText().toString());testMaster();}).show();
    }
    private void showProfile(){
        base("Lab Profile",3);heading("Laboratory Details");
        EditText name=edit("Lab name"),address=edit("Address"),phone=edit("Phone"),footer=edit("Report footer");
        name.setText(db.profile("lab_name"));address.setText(db.profile("lab_address"));phone.setText(db.profile("lab_phone"));footer.setText(db.profile("lab_footer"));
        content.addView(name);content.addView(address);content.addView(phone);content.addView(footer);
        content.addView(button("Save Lab Profile",()->{db.saveProfile("lab_name",name.getText().toString());db.saveProfile("lab_address",address.getText().toString());db.saveProfile("lab_phone",phone.getText().toString());db.saveProfile("lab_footer",footer.getText().toString());toast("Profile saved");}));
        content.addView(button("Upload / Change LT Signature",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK_SIGNATURE);}));
        content.addView(button("Choose Public Reports Folder",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,PICK_REPORT_FOLDER);}));
        body(db.profile("signature_path").isEmpty()?"No signature uploaded":"Signature image configured");
        body(db.profile("report_folder_uri").isEmpty()?"Public report folder not selected yet":"Public report folder configured");
        content.addView(button("Export Database Backup",()->backupDatabase()));
    }
    private void backupDatabase(){
        try{File src=getDatabasePath("maa_pathlab.db");File dir=new File(getExternalFilesDir(null),"Backup");dir.mkdirs();File dst=new File(dir,"MaaPathLab_Backup_"+System.currentTimeMillis()+".db");copy(src,dst);toast("Backup saved: "+dst.getAbsolutePath());}
        catch(Exception e){toast("Backup failed: "+e.getMessage());}
    }
    private void copy(File a,File b)throws Exception{try(InputStream in=new FileInputStream(a);OutputStream out=new FileOutputStream(b)){byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)out.write(buf,0,n);}}
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(res==RESULT_OK&&data!=null){
        if(req==PICK_SIGNATURE){try{Uri u=data.getData();InputStream in=getContentResolver().openInputStream(u);File f=new File(getFilesDir(),"lt_signature");try(OutputStream out=new FileOutputStream(f)){byte[] b=new byte[4096];int n;while((n=in.read(b))>0)out.write(b,0,n);}in.close();db.saveProfile("signature_path",f.getAbsolutePath());toast("Signature uploaded");}catch(Exception e){toast("Signature upload failed");}}
        if(req==PICK_REPORT_FOLDER){try{Uri u=data.getData();int flags=data.getFlags()&(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);getContentResolver().takePersistableUriPermission(u,flags);db.saveProfile("report_folder_uri",u.toString());toast("Public report folder selected");}catch(Exception e){toast("Folder selection failed: "+e.getMessage());}}
    }}
    private void generatePdf(long patientId){
        try{
            PdfDocument doc=new PdfDocument();PdfDocument.PageInfo pi=new PdfDocument.PageInfo.Builder(595,842,1).create();PdfDocument.Page page=doc.startPage(pi);Canvas c=page.getCanvas();Paint p=new Paint(3);p.setColor(Color.BLACK);p.setTextSize(18);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
            int y=45;c.drawText(db.profile("lab_name"),40,y,p);p.setTextSize(10);p.setTypeface(Typeface.NORMAL);y+=18;c.drawText(db.profile("lab_address"),40,y,p);y+=35;p.setTextSize(15);p.setTypeface(Typeface.BOLD);c.drawText("LABORATORY REPORT",40,y,p);y+=28;
            Cursor pt=db.patient(patientId);pt.moveToFirst();String nm=pt.getString(2),age=pt.getString(3),gender=pt.getString(4),mobile=pt.getString(5),doctor=pt.getString(6),date=pt.getString(7),code=pt.getString(1);pt.close();
            p.setTextSize(10);p.setTypeface(Typeface.NORMAL);c.drawText("Patient: "+nm+"     Patient ID: "+code,40,y,p);y+=17;c.drawText("Age/Sex: "+age+" / "+gender+"     Ref. Doctor: "+doctor,40,y,p);y+=17;c.drawText("Mobile: "+mobile+"     Date: "+date,40,y,p);y+=28;
            p.setTypeface(Typeface.BOLD);c.drawText("Test / Parameter",40,y,p);c.drawText("Result",300,y,p);c.drawText("Unit",380,y,p);c.drawText("Reference range",440,y,p);y+=8;c.drawLine(40,y,555,y,p);y+=18;p.setTypeface(Typeface.NORMAL);
            Cursor r=db.results(patientId);String last="";while(r.moveToNext()&&y<735){String tn=r.getString(r.getColumnIndexOrThrow("test_name"));if(!tn.equals(last)){p.setTypeface(Typeface.BOLD);c.drawText(tn,40,y,p);y+=17;last=tn;p.setTypeface(Typeface.NORMAL);}String param=r.getString(r.getColumnIndexOrThrow("parameter")),val=r.getString(r.getColumnIndexOrThrow("value")),unit=r.getString(r.getColumnIndexOrThrow("unit")),range=r.getString(r.getColumnIndexOrThrow("ref_range")),flag=r.getString(r.getColumnIndexOrThrow("flag"));c.drawText(param,40,y,p);c.drawText(val+(flag.isEmpty()?"":" "+flag),300,y,p);c.drawText(unit,380,y,p);c.drawText(range,440,y,p);y+=17;}r.close();
            y=Math.max(y+30,760);p.setTextSize(9);c.drawText(db.profile("lab_footer"),40,810,p);
            String sig=db.profile("signature_path");if(!sig.isEmpty()){Bitmap bm=BitmapFactory.decodeFile(sig);if(bm!=null){Bitmap scaled=Bitmap.createScaledBitmap(bm,100,45,true);c.drawBitmap(scaled,450,740,p);}}
            p.setTextSize(10);c.drawText("LT",500,800,p);doc.finishPage(page);
            File shareCopy=new File(getCacheDir(),code+"_Report.pdf");
            try(FileOutputStream fos=new FileOutputStream(shareCopy)){doc.writeTo(fos);}doc.close();
            boolean savedPublic=false;String folder=db.profile("report_folder_uri");
            if(!folder.isEmpty()){try{DocumentFile tree=DocumentFile.fromTreeUri(this,Uri.parse(folder));if(tree!=null&&tree.canWrite()){DocumentFile target=tree.createFile("application/pdf",code+"_Report.pdf");if(target!=null){try(OutputStream os=getContentResolver().openOutputStream(target.getUri())){try(InputStream is=new FileInputStream(shareCopy)){byte[] buf=new byte[8192];int n;while((n=is.read(buf))>0)os.write(buf,0,n);}}savedPublic=true;}}}catch(Exception ignored){}}
            if(savedPublic)toast("PDF saved in selected public folder and ready to share");
            else toast("PDF ready to share. Choose a public folder in Lab Profile to save a public copy.");
            sharePdf(shareCopy);
        }catch(Exception e){toast("PDF error: "+e.getMessage());}
    }
    private void sharePdf(File f){try{Uri u=FileProvider.getUriForFile(this,getPackageName()+".provider",f);Intent i=new Intent(Intent.ACTION_SEND);i.setType("application/pdf");i.putExtra(Intent.EXTRA_STREAM,u);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Share laboratory report"));}catch(Exception e){toast("Share failed: "+e.getMessage());}}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    @Override public void onBackPressed(){showHome();}
}
