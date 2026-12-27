package com.localeats.app;
import android.Manifest; import android.app.AlertDialog; import android.content.*; import android.content.pm.PackageManager;
import android.database.Cursor; import android.database.sqlite.*; import android.graphics.*; import android.location.*;
import android.net.*; import android.os.Bundle; import android.provider.MediaStore; import android.view.*; import android.widget.*;
import androidx.activity.result.*; import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity; import org.json.*; import java.io.*; import java.net.*; import java.util.*; import java.util.concurrent.*;
public class ApiActivity extends AppCompatActivity {
    private final ExecutorService executor=Executors.newSingleThreadExecutor();
    private final List<String[]> meals=new ArrayList<>();
    private ArrayAdapter<String> adapter; private ProgressBar progress; private Button retry;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b); setContentView(R.layout.activity_api);
        progress=findViewById(R.id.progress); retry=findViewById(R.id.retry);
        adapter=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1);
        ListView list=findViewById(R.id.list); list.setAdapter(adapter);
        list.setOnItemClickListener((p,v,pos,id)->startActivity(new Intent(this,FormActivity.class)
            .putExtra("name",meals.get(pos)[0]).putExtra("cuisine",meals.get(pos)[1])));
        retry.setOnClickListener(v->load());
        load();
    }
    private void load(){
        progress.setVisibility(View.VISIBLE); retry.setVisibility(View.GONE);
        executor.execute(()->{
            try{
                HttpURLConnection c=(HttpURLConnection)new URL("https://www.themealdb.com/api/json/v1/1/search.php?s=chicken").openConnection();
                c.setConnectTimeout(8000); c.setReadTimeout(8000);
                if(c.getResponseCode()!=200) throw new IOException("HTTP "+c.getResponseCode());
                StringBuilder s=new StringBuilder();
                try(BufferedReader in=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"))){
                    String line; while((line=in.readLine())!=null) s.append(line);
                }
                JSONArray a=new JSONObject(s.toString()).getJSONArray("meals");
                List<String[]> result=new ArrayList<>();
                for(int i=0;i<a.length();i++){
                    JSONObject m=a.getJSONObject(i);
                    result.add(new String[]{m.getString("strMeal"),m.getString("strArea")});
                }
                runOnUiThread(()->{
                    progress.setVisibility(View.GONE); meals.clear(); meals.addAll(result); adapter.clear();
                    for(String[] m:result) adapter.add(m[0]+" ("+m[1]+")");
                });
            }catch(Exception e){
                runOnUiThread(()->{
                    progress.setVisibility(View.GONE); retry.setVisibility(View.VISIBLE);
                    Toast.makeText(this,"Erreur de connexion",Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    @Override protected void onDestroy(){ executor.shutdownNow(); super.onDestroy(); }
}
