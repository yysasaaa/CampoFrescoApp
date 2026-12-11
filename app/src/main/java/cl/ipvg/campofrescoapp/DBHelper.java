package cl.ipvg.campofrescoapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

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

    public ArrayList<String> obtenerHistorial(String cliente) {
        ArrayList<String> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;
        if (cliente == null || cliente.isEmpty()) {
            cursor = db.rawQuery("SELECT id, cliente, producto, total FROM pedidos ORDER BY id DESC", null);
        } else {
            cursor = db.rawQuery("SELECT id, cliente, producto, total FROM pedidos WHERE cliente = ? OR cliente = 'Cliente' ORDER BY id DESC", new String[]{cliente});
        }

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String cli = cursor.getString(1);
                String prod = cursor.getString(2);
                int total = cursor.getInt(3);
                lista.add("Pedido #" + id + " - " + cli + "\nProductos: " + prod + "\nTotal a pagar: $" + total);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }
}