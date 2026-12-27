package com.localeats.app;
import android.Manifest; import android.app.AlertDialog; import android.content.*; import android.content.pm.PackageManager;
import android.database.Cursor; import android.database.sqlite.*; import android.graphics.*; import android.location.*;
import android.net.*; import android.os.Bundle; import android.provider.MediaStore; import android.view.*; import android.widget.*;
import androidx.activity.result.*; import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity; import org.json.*; import java.io.*; import java.net.*; import java.util.*; import java.util.concurrent.*;
public class FormActivity extends AppCompatActivity {
    private Db db; private Restaurant r;
    private EditText name,cuisine,phone,address; private RatingBar rating; private ImageView photo;
    private final ActivityResultLauncher<Intent> camera=registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),res->{
        if(res.getResultCode()!=RESULT_OK||res.getData()==null||res.getData().getExtras()==null) return;
        Bitmap bm=(Bitmap)res.getData().getExtras().get("data");
        if(bm==null) return;
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        bm.compress(Bitmap.CompressFormat.JPEG,90,out);
        r.photo=out.toByteArray(); photo.setImageBitmap(bm);
    });
    private final ActivityResultLauncher<String[]> permission=registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),res->{
        if(Boolean.TRUE.equals(res.get(Manifest.permission.ACCESS_FINE_LOCATION))) locate();
        else toast("Autorisez la position précise");
    });
    @Override protected void onCreate(Bundle b){
        super.onCreate(b); setContentView(R.layout.activity_form); db=new Db(this);
        name=findViewById(R.id.name); cuisine=findViewById(R.id.cuisine); phone=findViewById(R.id.phone);
        address=findViewById(R.id.address); rating=findViewById(R.id.rating); photo=findViewById(R.id.photo);
        r=db.get(getIntent().getLongExtra("id",0));
        if(r==null){
            r=new Restaurant();
            name.setText(getIntent().getStringExtra("name")); cuisine.setText(getIntent().getStringExtra("cuisine"));
        }else{
            name.setText(r.name); cuisine.setText(r.cuisine); phone.setText(r.phone);
            address.setText(r.address); rating.setRating(r.rating);
        }
        if(b!=null) r.photo=b.getByteArray("photo");
        if(r.photo!=null) photo.setImageBitmap(r.bitmap());
        findViewById(R.id.take).setOnClickListener(v->{
            try{ camera.launch(new Intent(MediaStore.ACTION_IMAGE_CAPTURE)); }
            catch(ActivityNotFoundException e){ toast("Caméra indisponible"); }
        });
        findViewById(R.id.locate).setOnClickListener(v->permission.launch(new String[]{
            Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION}));
        findViewById(R.id.save).setOnClickListener(v->save());
    }
    @Override protected void onSaveInstanceState(Bundle b){ super.onSaveInstanceState(b); b.putByteArray("photo",r.photo); }
    private void locate(){
        if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED) return;
        LocationManager lm=(LocationManager)getSystemService(LOCATION_SERVICE);
        if(!lm.isProviderEnabled(LocationManager.GPS_PROVIDER)){ toast("Activez le GPS"); return; }
        toast("Recherche de la position…");
        lm.requestSingleUpdate(LocationManager.GPS_PROVIDER,new LocationListener(){
            @Override public void onLocationChanged(Location l){ address.setText(l.getLatitude()+","+l.getLongitude()); }
            @Override public void onStatusChanged(String p,int s,Bundle e){ }
            @Override public void onProviderEnabled(String p){ }
            @Override public void onProviderDisabled(String p){ }
        },null);
    }
    private void save(){
        r.name=text(name); r.cuisine=text(cuisine); r.phone=text(phone); r.address=text(address); r.rating=rating.getRating();
        if(!Validator.name(r.name)){ name.setError("2 caractères minimum"); return; }
        if(!Validator.phone(r.phone)){ phone.setError("8 à 15 chiffres"); return; }
        db.save(r); finish();
    }
    private String text(EditText e){ return e.getText().toString().trim(); }
    private void toast(String s){ Toast.makeText(this,s,Toast.LENGTH_SHORT).show(); }
}
