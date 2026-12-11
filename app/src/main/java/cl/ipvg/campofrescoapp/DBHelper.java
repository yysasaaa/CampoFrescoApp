package cl.ipvg.campofrescoapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    public DBHelper(Context context) {
        super(context, "CampoFresco.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE pedidos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "cliente TEXT, " +
                "producto TEXT, " +
                "cantidad INTEGER, " +
                "total INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS pedidos");
        onCreate(db);
    }

    public boolean insertarPedido(String cliente, String producto, int cantidad, int total) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("cliente", cliente);
        valores.put("producto", producto);
        valores.put("cantidad", cantidad);
        valores.put("total", total);

        long resultado = db.insert("pedidos", null, valores);
        return resultado != -1;
    }
}