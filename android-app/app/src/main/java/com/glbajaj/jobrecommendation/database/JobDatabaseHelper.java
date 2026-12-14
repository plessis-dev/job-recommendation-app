package com.glbajaj.jobrecommendation.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.glbajaj.jobrecommendation.models.Job;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * SQLite Local Cache for Job Postings (Report Table 4.1 & TC-15 Offline handling).
 * Provides offline-first persistence so users can view cached jobs when network is interrupted.
 */
public class JobDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "job_cache.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_JOBS = "cached_jobs";
    public static final String COL_ID = "job_id";
    public static final String COL_TITLE = "title";
    public static final String COL_COMPANY = "company";
    public static final String COL_LOCATION = "location";
    public static final String COL_SALARY = "salary";
    public static final String COL_TYPE = "type";
    public static final String COL_INDUSTRY = "industry";
    public static final String COL_ELIGIBILITY = "eligibility";
    public static final String COL_SKILLS = "skills";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_DEADLINE = "deadline";
    public static final String COL_STATUS = "status";

    public JobDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createQuery = "CREATE TABLE " + TABLE_JOBS + " ("
                + COL_ID + " TEXT PRIMARY KEY, "
                + COL_TITLE + " TEXT, "
                + COL_COMPANY + " TEXT, "
                + COL_LOCATION + " TEXT, "
                + COL_SALARY + " TEXT, "
                + COL_TYPE + " TEXT, "
                + COL_INDUSTRY + " TEXT, "
                + COL_ELIGIBILITY + " TEXT, "
                + COL_SKILLS + " TEXT, "
                + COL_DESCRIPTION + " TEXT, "
                + COL_DEADLINE + " TEXT, "
                + COL_STATUS + " TEXT)";
        db.execSQL(createQuery);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_JOBS);
        onCreate(db);
    }

    public void insertOrUpdateJob(Job job) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_ID, job.getJobId());
        cv.put(COL_TITLE, job.getTitle());
        cv.put(COL_COMPANY, job.getCompany());
        cv.put(COL_LOCATION, job.getLocation());
        cv.put(COL_SALARY, job.getSalary());
        cv.put(COL_TYPE, job.getType());
        cv.put(COL_INDUSTRY, job.getIndustry());
        cv.put(COL_ELIGIBILITY, job.getEligibility());
        cv.put(COL_SKILLS, String.join(",", job.getSkills()));
        cv.put(COL_DESCRIPTION, job.getDescription());
        cv.put(COL_DEADLINE, job.getDeadline());
        cv.put(COL_STATUS, job.getStatus());

        db.insertWithOnConflict(TABLE_JOBS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<Job> getAllCachedJobs() {
        List<Job> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_JOBS + " WHERE " + COL_STATUS + " = 'approved'", null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Job job = new Job();
                job.setJobId(cursor.getString(cursor.getColumnIndexOrThrow(COL_ID)));
                job.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                job.setCompany(cursor.getString(cursor.getColumnIndexOrThrow(COL_COMPANY)));
                job.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)));
                job.setSalary(cursor.getString(cursor.getColumnIndexOrThrow(COL_SALARY)));
                job.setType(cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)));
                job.setIndustry(cursor.getString(cursor.getColumnIndexOrThrow(COL_INDUSTRY)));
                job.setEligibility(cursor.getString(cursor.getColumnIndexOrThrow(COL_ELIGIBILITY)));
                String skillsStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILLS));
                if (skillsStr != null && !skillsStr.isEmpty()) {
                    job.setSkills(Arrays.asList(skillsStr.split(",")));
                }
                job.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                job.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow(COL_DEADLINE)));
                job.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)));
                list.add(job);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }
}
