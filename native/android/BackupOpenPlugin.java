package __PACKAGE__;

import android.content.Intent;
import android.net.Uri;
import android.util.Base64;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Abre una copia de seguridad (.asig) al tocar el archivo.
 * - getPending(): devuelve {data(base64)} si hay un archivo esperando, o {} si no.
 * - Evento "backupOpened": llega un archivo con la app ya abierta.
 */
@CapacitorPlugin(name = "BackupOpen")
public class BackupOpenPlugin extends Plugin {

    @Override
    protected void handleOnNewIntent(Intent intent) {
        super.handleOnNewIntent(intent);
        if (fileUri(intent) != null) {
            getActivity().setIntent(intent);
            notifyListeners("backupOpened", new JSObject(), true);
        }
    }

    private Uri fileUri(Intent i) {
        if (i == null || !Intent.ACTION_VIEW.equals(i.getAction())) return null;
        // Si la app se reabre desde "recientes", no volver a cargar una copia vieja
        if ((i.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return null;
        Uri u = i.getData();
        if (u == null) return null;
        String s = u.getScheme();
        return ("content".equals(s) || "file".equals(s)) ? u : null;
    }

    @PluginMethod
    public void getPending(PluginCall call) {
        JSObject out = new JSObject();
        Intent i = getActivity().getIntent();
        Uri u = fileUri(i);
        if (u == null) {
            call.resolve(out);
            return;
        }
        i.setAction(Intent.ACTION_MAIN);
        try (InputStream in = getContext().getContentResolver().openInputStream(u);
             ByteArrayOutputStream bo = new ByteArrayOutputStream()) {
            if (in == null) {
                call.reject("no_stream");
                return;
            }
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
                if (bo.size() > 60 * 1024 * 1024) {
                    call.reject("too_big");
                    return;
                }
            }
            out.put("data", Base64.encodeToString(bo.toByteArray(), Base64.NO_WRAP));
            call.resolve(out);
        } catch (Exception e) {
            call.reject("error: " + e.getMessage());
        }
    }
}
