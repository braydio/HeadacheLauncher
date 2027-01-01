package com.custodian.field;

import android.animation.ValueAnimator;
import android.graphics.*;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;

/** Interactive pages: no polling or animation after leaving the home surface. */
final class ReactivePage extends LinearLayout {
    final FieldActivity a; final Reactive r; final int page; final boolean compact;
    TextView title,subtitle,output; ImageView art; SeekBar seek; Glyph toggle; LinearLayout playback, mediaBody; Spectrum spectrum; boolean seeking, playing; String trackKey="";
    ReactivePage(FieldActivity a,int page,boolean compact){super(a);this.a=a;this.r=a.reactive;this.page=page;this.compact=compact;setOrientation(VERTICAL);setPadding(a.dp(2),a.dp(4),a.dp(2),a.dp(4));
        switch(page){case WidgetPages.MEDIA:media();break;case WidgetPages.CONTROLS:if(compact||r.mode()==0||r.mode()==3)a.fill(this,a.action("Open controls",r::openControls));else a.fill(this,r.controls());break;case WidgetPages.COMPANION:companion();break;case WidgetPages.SSH:ssh();break;}
    }
    void media(){mediaBody=a.vertical();a.fill(this,mediaBody);
        LinearLayout row=a.horizontal();art=new ImageView(a);art.setScaleType(ImageView.ScaleType.CENTER_CROP);art.setBackground(a.shape(FieldActivity.LINE,12,0));art.setClipToOutline(true);row.addView(art,new LayoutParams(a.dp(64),a.dp(64)));LinearLayout labels=a.vertical();labels.setPadding(a.dp(12),0,0,0);title=a.text("",19,FieldActivity.INK,false);title.setSingleLine();title.setEllipsize(android.text.TextUtils.TruncateAt.END);a.fill(labels,title);subtitle=a.text("",13,FieldActivity.MUTED,false);subtitle.setSingleLine();subtitle.setEllipsize(android.text.TextUtils.TruncateAt.END);subtitle.setPadding(0,a.dp(5),0,0);a.fill(labels,subtitle);row.addView(labels,new LayoutParams(0,-2,1));row.setOnClickListener(v->r.openPackage("com.spotify.music"));row.setContentDescription("Open Spotify");a.fill(mediaBody,row);a.space(mediaBody,10);
        spectrum=new Spectrum(a);mediaBody.addView(spectrum,new LayoutParams(-1,a.dp(28)));seek=new SeekBar(a);seek.setMax(1000);seek.setContentDescription("Track position");a.fill(mediaBody,seek);seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){seeking=true;b.getParent().requestDisallowInterceptTouchEvent(true);}public void onStopTrackingTouch(SeekBar b){seeking=false;b.getParent().requestDisallowInterceptTouchEvent(false);MediaController c=r.spotify();if(c!=null&&c.getMetadata()!=null){long duration=c.getMetadata().getLong(MediaMetadata.METADATA_KEY_DURATION);if(duration>0)try{c.getTransportControls().seekTo(duration*b.getProgress()/1000);}catch(RuntimeException ignored){}}}public void onProgressChanged(SeekBar b,int n,boolean fromUser){}});
        playback=a.horizontal();playback.setGravity(Gravity.CENTER);a.iconIn(playback,a.icon("previous",FieldActivity.AMBER,22,"Previous track",()->r.mediaAction("previous")),52,48);toggle=a.icon("play",FieldActivity.AMBER,24,"Play or pause",()->r.mediaAction("toggle"));toggle.setBackground(a.shape(0xff25282b,26,0));a.ripple(toggle);a.iconIn(playback,toggle,56,52);a.iconIn(playback,a.icon("next",FieldActivity.AMBER,22,"Next track",()->r.mediaAction("next")),52,48);a.fill(mediaBody,playback);output=a.text("",12,FieldActivity.MUTED,false);output.setMinHeight(a.dp(48));output.setGravity(Gravity.CENTER_VERTICAL);output.setFocusable(true);a.ripple(output);output.setOnClickListener(v->a.openSystem(new android.content.Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)));a.fill(mediaBody,output);update();}
    void update(){if(page!=WidgetPages.MEDIA||title==null)return;MediaController c=r.spotify();if(c==null){playing=false;spectrum.active=false;mediaBody.setVisibility(GONE);trackKey="";return;}mediaBody.setVisibility(VISIBLE);MediaMetadata m=c.getMetadata();PlaybackState s=c==null?null:c.getPlaybackState();playing=s!=null&&s.getState()==PlaybackState.STATE_PLAYING;String name=m==null?null:m.getString(MediaMetadata.METADATA_KEY_TITLE),artist=m==null?null:m.getString(MediaMetadata.METADATA_KEY_ARTIST);title.setText(name==null?"":name);title.setVisibility(name==null||name.trim().isEmpty()?GONE:VISIBLE);subtitle.setText(artist==null?"":artist);subtitle.setVisibility(artist==null||artist.trim().isEmpty()?GONE:VISIBLE);String key=String.valueOf(name)+"\n"+artist;if(!key.equals(trackKey)){trackKey=key;Bitmap b=m==null?null:m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);if(b==null&&m!=null)b=m.getBitmap(MediaMetadata.METADATA_KEY_ART);art.setImageBitmap(b);art.setVisibility(b==null?GONE:VISIBLE);if(b!=null&&r.motion()){art.setAlpha(.25f);art.animate().alpha(1).setDuration(300).start();}}toggle.kind=playing?"pause":"play";toggle.invalidate();toggle.setContentDescription(playing?"Pause":"Play");long duration=m==null?0:m.getLong(MediaMetadata.METADATA_KEY_DURATION);boolean seekable=s!=null&&(s.getActions()&PlaybackState.ACTION_SEEK_TO)!=0&&duration>0;seek.setEnabled(seekable);seek.setVisibility(seekable&&!compact?VISIBLE:GONE);spectrum.setVisibility(compact?GONE:VISIBLE);if(!seeking){long pos=s==null?0:s.getPosition();if(playing&&s.getLastPositionUpdateTime()>0)pos+=(long)((SystemClock.elapsedRealtime()-s.getLastPositionUpdateTime())*s.getPlaybackSpeed());seek.setProgress(duration>0?(int)Math.max(0,Math.min(1000,pos*1000.0/duration)):0);}spectrum.active=playing;spectrum.invalidate();String outputs=r.outputs();String device=outputs.isEmpty()?"":outputs+"  ›";output.setVisibility(device.isEmpty()||compact?GONE:VISIBLE);if(output!=null&&!device.contentEquals(output.getText())){output.setText(device);if(r.motion()){output.setAlpha(.45f);output.animate().alpha(1).setDuration(260).start();}}}
    void companion(){
        LinearLayout row=a.horizontal();
        LivingCompanion viewport=new LivingCompanion(a);int size=compact?64:112;row.addView(viewport,new LayoutParams(a.dp(size),a.dp(size)));
        LinearLayout labels=a.vertical();labels.setPadding(a.dp(14),0,0,0);TextView name=a.text(r.companionDisplayName(),compact?18:22,FieldActivity.INK,false);name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);a.fill(labels,name);if(!compact){a.space(labels,8);a.fill(labels,a.action("Open",r::companion));}row.addView(labels,new LayoutParams(0,-2,1));row.setOnClickListener(v->r.companion());a.fill(this,row);
        // Avatar and app configuration live in the widget menu / launcher settings.
    }
    void ssh(){String target=a.prefs.getString("sshTarget","");TextView address=a.text(target,16,FieldActivity.INK,true);address.setMaxLines(2);address.setEllipsize(android.text.TextUtils.TruncateAt.END);if(!compact&&!target.trim().isEmpty()){a.fill(this,address);a.space(this,10);}LinearLayout row=a.horizontal();if(!target.trim().isEmpty())row.addView(a.action("Connect",r::ssh),new LayoutParams(0,-2,1));LayoutParams edit=new LayoutParams(-2,-2);edit.leftMargin=a.dp(10);row.addView(a.action("Edit",r::sshConfig),edit);a.fill(this,row);}
    final class ViewportFrame extends View {final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);ViewportFrame(FieldActivity a){super(a);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}protected void onDraw(Canvas c){p.setColor(FieldActivity.AMBER);p.setStrokeWidth(a.dp(1));p.setStyle(Paint.Style.STROKE);float m=a.dp(2),l=a.dp(11),w=getWidth(),h=getHeight();Path path=new Path();path.moveTo(m,m+l);path.lineTo(m,m);path.lineTo(m+l,m);path.moveTo(w-m-l,m);path.lineTo(w-m,m);path.lineTo(w-m,m+l);path.moveTo(m,h-m-l);path.lineTo(m,h-m);path.lineTo(m+l,h-m);path.moveTo(w-m-l,h-m);path.lineTo(w-m,h-m);path.lineTo(w-m,h-m-l);c.drawPath(path,p);}}
    final class Spectrum extends View {
        final Paint p=new Paint(3);boolean active;
        Spectrum(FieldActivity a){super(a);setContentDescription("Audio frequency spectrum");setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);if(!isShown()||!a.kinetic.motion()||!a.kinetic.enabled("kineticResonance")||a.kinetic.spectrum==0)return;
            float w=getWidth()/(float)FrequencyResponse.BANDS,h=getHeight(),mid=h/2;
            for(int i=0;i<FrequencyResponse.BANDS;i++){
                float v=a.kinetic.spectrumBand(i);if(v<.001f)continue;
                float half=Math.max(.6f,h*.46f*v),x=(i+.5f)*w;
                p.setColor(a.accentTint((int)(v*45)));c.drawRoundRect(x-w*.43f,mid-half-1,x+w*.43f,mid+half+1,w*.4f,w*.4f,p);
                p.setColor(a.accentTint((int)(Math.min(1,v*1.35f)*235)));c.drawRoundRect(x-w*.23f,mid-half,x+w*.23f,mid+half,w*.23f,w*.23f,p);
            }
            if(a.kinetic.resonanceAnimating())postInvalidateOnAnimation();
        }
    }
}
