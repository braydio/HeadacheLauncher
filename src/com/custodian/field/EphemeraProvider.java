package com.custodian.field;
import android.content.*;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.webkit.MimeTypeMap;
import java.io.*;
/** Private temporary files; only explicitly granted, unguessable exact URIs are shared. */
public final class EphemeraProvider extends ContentProvider {
    static final String AUTH="com.custodian.field.ephemera";
    static File dir(Context c){File d=new File(c.getFilesDir(),"ephemera");d.mkdirs();return d;}
    static Uri uri(String name){return Uri.parse("content://"+AUTH+"/"+name);}
    File file(Uri uri){String name=uri.getLastPathSegment();if(uri.getPathSegments().size()!=1||!EphemeraLogic.ownedName(name))throw new SecurityException("Invalid temporary file");return new File(dir(getContext()),name);}
    @Override public boolean onCreate(){return true;}
    @Override public String getType(Uri uri){String n=file(uri).getName();String type=MimeTypeMap.getSingleton().getMimeTypeFromExtension(n.substring(n.lastIndexOf('.')+1));return type==null?"application/octet-stream":type;}
    @Override public Cursor query(Uri uri,String[] projection,String sel,String[] args,String sort){File f=file(uri);String[] cols=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;MatrixCursor c=new MatrixCursor(cols);Object[] row=new Object[cols.length];for(int i=0;i<cols.length;i++){if(OpenableColumns.DISPLAY_NAME.equals(cols[i]))row[i]=f.getName();if(OpenableColumns.SIZE.equals(cols[i]))row[i]=f.length();}c.addRow(row);return c;}
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{File f=file(uri);if(!f.isFile())throw new FileNotFoundException();if(!mode.equals("r")&&!mode.equals("w")&&!mode.equals("wt")&&!mode.equals("rw")&&!mode.equals("rwt"))throw new FileNotFoundException();return ParcelFileDescriptor.open(f,ParcelFileDescriptor.parseMode(mode));}
    @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
    @Override public int update(Uri u,ContentValues v,String s,String[] args){throw new UnsupportedOperationException();}
    @Override public int delete(Uri u,String s,String[] args){throw new UnsupportedOperationException();}
}
