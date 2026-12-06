package com.maapathlab.lis;

import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class PatientDb extends SQLiteOpenHelper {
    public PatientDb(Context c) { super(c, "maa_pathlab.db", null, 1); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE patients(id INTEGER PRIMARY KEY AUTOINCREMENT, patient_code TEXT UNIQUE, name TEXT NOT NULL, age TEXT, gender TEXT, mobile TEXT, doctor TEXT, created TEXT)");
        db.execSQL("CREATE TABLE tests(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE, category TEXT, method TEXT, parameter TEXT, unit TEXT, male_range TEXT, female_range TEXT, child_range TEXT)");
        db.execSQL("CREATE TABLE results(id INTEGER PRIMARY KEY AUTOINCREMENT, patient_id INTEGER, test_id INTEGER, parameter TEXT, value TEXT, unit TEXT, ref_range TEXT, flag TEXT, FOREIGN KEY(patient_id) REFERENCES patients(id), FOREIGN KEY(test_id) REFERENCES tests(id))");
        db.execSQL("CREATE TABLE profile(k TEXT PRIMARY KEY, v TEXT)");
        seed(db);
    }

    private void seed(SQLiteDatabase db) {
        addTest(db,"CBC 3-Part","Hematology","Machine category (manual entry)","Hemoglobin|Total WBC Count|RBC Count|Hematocrit / PCV|MCV|MCH|MCHC|RDW-CV|Platelet Count|MPV|Neutrophils|Lymphocytes|MID","g/dL|/µL|million/µL|%|fL|pg|g/dL|%|/µL|fL|%|%|%", "12.0–17.5|4000–11000|4.0–6.0|36–52|80–100|27–33|32–36|11.5–14.5|150000–450000|7.5–12|40–80|20–40|2–15","12.0–15.5|4000–11000|3.8–5.2|36–46|80–100|27–33|32–36|11.5–14.5|150000–450000|7.5–12|40–80|20–40|2–15","11.0–16.0|5000–15000|3.8–5.2|35–45|75–95|24–30|30–36|11.5–15|150000–450000|7–12|35–65|25–55|2–15");
        addTest(db,"Hemoglobin","Hematology","Manual / Machine","Hemoglobin","g/dL","13.0–17.0","12.0–15.0","11.0–16.0");
        addTest(db,"Total WBC Count","Hematology","Manual / Machine","Total WBC Count","/µL","4000–11000","4000–11000","5000–15000");
        addTest(db,"Platelet Count","Hematology","Manual / Machine","Platelet Count","/µL","150000–450000","150000–450000","150000–450000");
        addTest(db,"Blood Glucose (Fasting)","Biochemistry","Machine category (manual entry)","Glucose","mg/dL","70–100","70–100","70–100");
        addTest(db,"Blood Glucose (PP)","Biochemistry","Machine category (manual entry)","Glucose","mg/dL","70–140","70–140","70–140");
        addTest(db,"Urea","Biochemistry","Machine category (manual entry)","Urea","mg/dL","15–40","15–40","10–40");
        addTest(db,"Creatinine","Biochemistry","Machine category (manual entry)","Creatinine","mg/dL","0.7–1.3","0.6–1.1","0.3–0.7");
        addTest(db,"SGOT / AST","Biochemistry","Machine category (manual entry)","SGOT / AST","U/L","5–40","5–40","5–40");
        addTest(db,"SGPT / ALT","Biochemistry","Machine category (manual entry)","SGPT / ALT","U/L","5–41","5–41","5–40");
        addTest(db,"Total Cholesterol","Biochemistry","Machine category (manual entry)","Total Cholesterol","mg/dL","<200","<200","<170");
        addTest(db,"HbA1c","Biochemistry","Machine category (manual entry)","HbA1c","%","<5.7","<5.7","<5.7");
        addTest(db,"Widal","Serology","Manual kit","TO / TH / AH / BH","Titre","Negative","Negative","Negative");
        addTest(db,"RA / RF","Serology","Manual kit","Rheumatoid Factor","IU/mL","<14","<14","<14");
        addTest(db,"CRP","Serology","Manual kit","C-Reactive Protein","mg/L","<6","<6","<6");
        addTest(db,"Dengue NS1","Serology","Manual kit","Dengue NS1 Antigen","Qualitative","Negative","Negative","Negative");
        addTest(db,"Dengue IgM","Serology","Manual kit","Dengue IgM Antibody","Qualitative","Negative","Negative","Negative");
        addTest(db,"Malaria Antigen","Serology","Manual kit","Malaria Antigen","Qualitative","Negative","Negative","Negative");
        addTest(db,"Pregnancy Test","Serology","Manual kit","Urine hCG","Qualitative","Negative","Negative","Negative");
        addTest(db,"Urine Routine","Clinical Pathology","Manual","Colour / Appearance / Protein / Sugar / Pus cells","Various","Normal","Normal","Normal");
        put(db,"lab_name","Maa PathLab");
        put(db,"lab_address","At Gopalganj, Seoni, Madhya Pradesh");
        put(db,"lab_phone","");
        put(db,"lab_footer","Reference ranges are general guides; verify method-specific ranges and review results before release.");
        put(db,"signature_path","");
    }

    private void addTest(SQLiteDatabase db,String name,String cat,String method,String params,String units,String mr,String fr,String cr) {
        ContentValues v=new ContentValues(); v.put("name",name);v.put("category",cat);v.put("method",method);v.put("parameter",params);v.put("unit",units);v.put("male_range",mr);v.put("female_range",fr);v.put("child_range",cr);
        db.insertWithOnConflict("tests",null,v,SQLiteDatabase.CONFLICT_IGNORE);
    }
    private void put(String k,String v){ ContentValues c=new ContentValues();c.put("k",k);c.put("v",v);getWritableDatabase().insertWithOnConflict("profile",null,c,SQLiteDatabase.CONFLICT_REPLACE); }
    public void saveProfile(String k,String v){put(k,v);}
    public String profile(String k){Cursor c=getReadableDatabase().rawQuery("SELECT v FROM profile WHERE k=?",new String[]{k});String s="";if(c.moveToFirst())s=c.getString(0);c.close();return s;}
    @Override public void onUpgrade(SQLiteDatabase db,int oldV,int newV){}

    public long addPatient(String name,String age,String gender,String mobile,String doctor) {
        String code="MP"+new SimpleDateFormat("yyMMddHHmmss",Locale.US).format(new Date());
        ContentValues v=new ContentValues();v.put("patient_code",code);v.put("name",name);v.put("age",age);v.put("gender",gender);v.put("mobile",mobile);v.put("doctor",doctor);v.put("created",new SimpleDateFormat("dd-MM-yyyy HH:mm",Locale.getDefault()).format(new Date()));
        return getWritableDatabase().insert("patients",null,v);
    }
    public Cursor patients(String q){return getReadableDatabase().rawQuery("SELECT * FROM patients WHERE name LIKE ? OR patient_code LIKE ? OR mobile LIKE ? ORDER BY id DESC",new String[]{"%"+q+"%","%"+q+"%","%"+q+"%"});}
    public Cursor patient(long id){return getReadableDatabase().rawQuery("SELECT * FROM patients WHERE id=?",new String[]{String.valueOf(id)});}
    public Cursor tests(){return getReadableDatabase().rawQuery("SELECT * FROM tests ORDER BY category,name",null);}
    public Cursor test(long id){return getReadableDatabase().rawQuery("SELECT * FROM tests WHERE id=?",new String[]{String.valueOf(id)});}
    public long addTest(String name,String cat,String method,String parameter,String unit,String mr,String fr,String cr){
        ContentValues v=new ContentValues();v.put("name",name);v.put("category",cat);v.put("method",method);v.put("parameter",parameter);v.put("unit",unit);v.put("male_range",mr);v.put("female_range",fr);v.put("child_range",cr);
        return getWritableDatabase().insertWithOnConflict("tests",null,v,SQLiteDatabase.CONFLICT_REPLACE);
    }
    public void saveResults(long patientId,long testId,String[] params,String[] values,String[] units,String[] ranges){
        SQLiteDatabase db=getWritableDatabase();db.delete("results","patient_id=? AND test_id=?",new String[]{""+patientId,""+testId});
        for(int i=0;i<params.length;i++){
            String flag=flag(values[i],ranges[i]);
            ContentValues v=new ContentValues();v.put("patient_id",patientId);v.put("test_id",testId);v.put("parameter",params[i]);v.put("value",values[i]);v.put("unit",units[i]);v.put("ref_range",ranges[i]);v.put("flag",flag);db.insert("results",null,v);
        }
    }
    private String flag(String value,String range){
        try{
            double n=Double.parseDouble(value.trim().replace(",",""));
            String r=range.replace("–","-").replace("—","-").replace(" ","");
            if(r.startsWith("<")) return n<Double.parseDouble(r.substring(1))?"":"H";
            if(r.startsWith(">")) return n>Double.parseDouble(r.substring(1))?"":"L";
            String[] p=r.split("-");
            if(p.length==2){double lo=Double.parseDouble(p[0]),hi=Double.parseDouble(p[1]);return n<lo?"L":n>hi?"H":"";}
        }catch(Exception ignored){}
        return "";
    }
    public Cursor results(long patientId){return getReadableDatabase().rawQuery("SELECT r.*,t.name AS test_name FROM results r LEFT JOIN tests t ON t.id=r.test_id WHERE r.patient_id=? ORDER BY t.name,r.id",new String[]{""+patientId});}
    public Cursor patientTests(long patientId){return getReadableDatabase().rawQuery("SELECT DISTINCT t.id,t.name,t.category FROM tests t JOIN results r ON r.test_id=t.id WHERE r.patient_id=? ORDER BY t.name",new String[]{""+patientId});}
}
