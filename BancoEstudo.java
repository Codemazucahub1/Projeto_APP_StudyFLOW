package com.app.studyflow;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BancoEstudos extends SQLiteOpenHelper {

    private static final String NOME_BANCO = "studyflow.db";
    private static final int VERSAO = 1;

    public BancoEstudos(Context context) {
        super(context, NOME_BANCO, null, VERSAO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE sessoes (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "data TEXT," +
                        "estudo INTEGER," +
                        "descanso INTEGER)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS sessoes");
        onCreate(db);
    }

    public void salvarSessao(String data, int estudo, int descanso) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("data", data);
        values.put("estudo", estudo);
        values.put("descanso", descanso);

        db.insert("sessoes", null, values);

        db.close();
    }
}
