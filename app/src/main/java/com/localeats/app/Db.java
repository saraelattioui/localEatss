package com.localeats.app;
import android.Manifest; import android.app.AlertDialog; import android.content.*; import android.content.pm.PackageManager;
import android.database.Cursor; import android.database.sqlite.*; import android.graphics.*; import android.location.*;
import android.net.*; import android.os.Bundle; import android.provider.MediaStore; import android.view.*; import android.widget.*;
import androidx.activity.result.*; import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity; import org.json.*; import java.io.*; import java.net.*; import java.util.*; import java.util.concurrent.*;
public class Db extends SQLiteOpenHelper {
    Db(Context c){ super(c,"localeats.db",null,1); }
    @Override public void onCreate(SQLiteDatabase d){
        d.execSQL("CREATE TABLE resto(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,cuisine TEXT,phone TEXT,address TEXT,rating REAL,photo BLOB)");
d.execSQL("INSERT INTO resto(name,cuisine,phone,address,rating) VALUES('Burger House','Américaine · Burgers · 50 DH','','',0)");
d.execSQL("INSERT INTO resto(name,cuisine,phone,address,rating) VALUES('Pizza Time','Italienne · Pizzas · 65 DH','','',0)");
d.execSQL("INSERT INTO resto(name,cuisine,phone,address,rating) VALUES('Sushi World','Japonaise · Sushi · 80 DH','','',0)");
d.execSQL("INSERT INTO resto(name,cuisine,phone,address,rating) VALUES('Tacos Express','Fast-food · Tacos · 40 DH','','',0)");
d.execSQL("INSERT INTO resto(name,cuisine,phone,address,rating) VALUES('Chicken Spot','Fast-food · Poulet · 55 DH','','',0)");
    }
    @Override public void onUpgrade(SQLiteDatabase d,int a,int b){ }
    void save(Restaurant r){
        ContentValues v=new ContentValues();
        v.put("name",r.name); v.put("cuisine",r.cuisine); v.put("phone",r.phone);
        v.put("address",r.address); v.put("rating",r.rating); v.put("photo",r.photo);
        if(r.id==0) getWritableDatabase().insert("resto",null,v);
        else getWritableDatabase().update("resto",v,"id=?",new String[]{""+r.id});
    }
    void delete(long id){ getWritableDatabase().delete("resto","id=?",new String[]{""+id}); }
    List<Restaurant> all(){ return query(null,null); }
    Restaurant get(long id){ List<Restaurant> l=query("id=?",new String[]{""+id}); return l.isEmpty()?null:l.get(0); }
    private List<Restaurant> query(String where,String[] args){
        List<Restaurant> list=new ArrayList<>();
        try(Cursor c=getReadableDatabase().query("resto",null,where,args,null,null,"name")){
            while(c.moveToNext()){
                Restaurant r=new Restaurant();
                r.id=c.getLong(0); r.name=c.getString(1); r.cuisine=c.getString(2); r.phone=c.getString(3);
                r.address=c.getString(4); r.rating=c.getFloat(5); r.photo=c.getBlob(6);
                list.add(r);
            }
        }
        return list;
    }
}
