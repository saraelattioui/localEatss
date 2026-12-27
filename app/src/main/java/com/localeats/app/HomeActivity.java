/*
 * Projet : LocalEats
 * Fichier : HomeActivity.java
 * Description : Affichage et détails des restaurants
 * Responsable(s) : Sara Elattioui
 */

package com.localeats.app;
import android.Manifest; import android.app.AlertDialog; import android.content.*; import android.content.pm.PackageManager;
import android.database.Cursor; import android.database.sqlite.*; import android.graphics.*; import android.location.*;
import android.net.*; import android.os.Bundle; import android.provider.MediaStore; import android.view.*; import android.widget.*;
import androidx.activity.result.*; import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity; import org.json.*; import java.io.*; import java.net.*; import java.util.*; import java.util.concurrent.*;
public class HomeActivity extends AppCompatActivity {
    private Db db; private ArrayAdapter<Restaurant> adapter;
    private final BroadcastReceiver network=new BroadcastReceiver(){
        @Override public void onReceive(Context c,Intent i){
            boolean off=i.getBooleanExtra(ConnectivityManager.EXTRA_NO_CONNECTIVITY,false);
            findViewById(R.id.offline).setVisibility(off?View.VISIBLE:View.GONE);
        }
    };
    @Override protected void onCreate(Bundle b){
        super.onCreate(b); setContentView(R.layout.activity_home); db=new Db(this);
        adapter=new ArrayAdapter<Restaurant>(this,R.layout.item_restaurant){
            @Override public View getView(int pos,View v,ViewGroup parent){
                if(v==null) v=getLayoutInflater().inflate(R.layout.item_restaurant,parent,false);
                Restaurant r=getItem(pos);
                ((TextView)v.findViewById(R.id.title)).setText(r.name);
                ((TextView)v.findViewById(R.id.subtitle)).setText(r.cuisine+" • "+r.rating+" ★");
                ImageView img=v.findViewById(R.id.thumb);
                if(r.photo!=null) img.setImageBitmap(r.bitmap()); else img.setImageResource(android.R.drawable.ic_menu_camera);
                return v;
            }
        };
        ListView list=findViewById(R.id.listRestaurants);
        list.setAdapter(adapter); list.setEmptyView(findViewById(R.id.empty));
        list.setOnItemClickListener((p,v,pos,id)->
            startActivity(new Intent(this,DetailActivity.class).putExtra("id",adapter.getItem(pos).id)));
        findViewById(R.id.menu).setOnClickListener(this::showMenu);
        String email=getIntent().getStringExtra("USER_EMAIL");
        if(b==null) Toast.makeText(this,"Bienvenue "+email,Toast.LENGTH_LONG).show();
        findViewById(R.id.add).setOnClickListener(v->startActivity(new Intent(this,FormActivity.class)));
    }
    @Override protected void onResume(){ super.onResume(); adapter.clear(); adapter.addAll(db.all()); }
    @Override protected void onStart(){ super.onStart(); registerReceiver(network,new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)); }
    @Override protected void onStop(){ unregisterReceiver(network); super.onStop(); }
    private void showMenu(View anchor){
        PopupMenu menu=new PopupMenu(this,anchor);
        menu.getMenuInflater().inflate(R.menu.main,menu.getMenu());
        menu.setOnMenuItemClickListener(item->{
            if(item.getItemId()==R.id.home) startActivity(new Intent(this,MainActivity.class));
            else if(item.getItemId()==R.id.ideas) startActivity(new Intent(this,ApiActivity.class));
            else new AlertDialog.Builder(this).setTitle("LocalEats").setMessage("Vos bonnes adresses locales.").setPositiveButton("OK",null).show();
            return true;
        });
        menu.show();
    }
}
