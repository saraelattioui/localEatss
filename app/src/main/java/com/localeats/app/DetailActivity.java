package com.localeats.app;
import android.Manifest; import android.app.AlertDialog; import android.content.*; import android.content.pm.PackageManager;
import android.database.Cursor; import android.database.sqlite.*; import android.graphics.*; import android.location.*;
import android.net.*; import android.os.Bundle; import android.provider.MediaStore; import android.view.*; import android.widget.*;
import androidx.activity.result.*; import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity; import org.json.*; import java.io.*; import java.net.*; import java.util.*; import java.util.concurrent.*;
public class DetailActivity extends AppCompatActivity {
    private Db db; private long id; private Restaurant r;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b); setContentView(R.layout.activity_detail); db=new Db(this);
        id=getIntent().getLongExtra("id",0);
        findViewById(R.id.call).setOnClickListener(v->open("tel:"+Uri.encode(r.phone),Intent.ACTION_DIAL));
        findViewById(R.id.map).setOnClickListener(v->open("geo:0,0?q="+Uri.encode(r.address),Intent.ACTION_VIEW));
        findViewById(R.id.edit).setOnClickListener(v->startActivity(new Intent(this,FormActivity.class).putExtra("id",id)));
        findViewById(R.id.delete).setOnClickListener(v->new AlertDialog.Builder(this)
            .setTitle("Supprimer ?").setMessage("Cette action est définitive.")
            .setPositiveButton("Supprimer",(d,w)->{ db.delete(id); finish(); })
            .setNegativeButton("Annuler",null).show());
    }
    @Override protected void onResume(){
        super.onResume(); r=db.get(id);
        if(r==null){ finish(); return; }
        ((TextView)findViewById(R.id.info)).setText(r.name+"\n"+r.cuisine+" • "+r.rating+" ★\n"+r.phone+"\n"+r.address);
        ((ImageView)findViewById(R.id.photo)).setImageBitmap(r.bitmap());
    }
    private void open(String uri,String action){
        try{ startActivity(new Intent(action,Uri.parse(uri))); }
        catch(ActivityNotFoundException e){ Toast.makeText(this,"Aucune application disponible",Toast.LENGTH_SHORT).show(); }
    }
}
