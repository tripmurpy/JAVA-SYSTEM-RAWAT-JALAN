package storage;

import java.io.*;
import java.util.Vector;
import javax.microedition.rms.*;
import model.Dokter;

public class DokterStorage {
    private static final String STORE_NAME = "dokter";

    public DokterStorage() {
        seedJikaBelumAda();
    }

    private void seedJikaBelumAda() {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(STORE_NAME, true);
            if (rs.getNumRecords() == 0) {
                tambahRecord(rs, new Dokter("D001", "dr. Andi Wijaya", "Umum", "Senin-Jumat", "08:00-14:00"));
                tambahRecord(rs, new Dokter("D002", "dr. Maya Sari", "Anak", "Selasa-Kamis", "09:00-15:00"));
                tambahRecord(rs, new Dokter("D003", "dr. Rudi Hartono", "Umum", "Senin-Rabu", "10:00-16:00"));
                tambahRecord(rs, new Dokter("D004", "drg. Sinta Dewi", "Gigi", "Senin-Jumat", "08:00-14:00"));
                tambahRecord(rs, new Dokter("D005", "dr. Lina Kusuma", "Kandungan", "Selasa-Sabtu", "09:00-15:00"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            tutupStore(rs);
        }
    }

    public Vector ambilSemua() {
        Vector daftar = new Vector();
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(STORE_NAME, false);
            RecordEnumeration re = rs.enumerateRecords(null, null, false);
            while (re.hasNextElement()) {
                int id = re.nextRecordId();
                byte[] data = rs.getRecord(id);
                daftar.addElement(deserialize(data));
            }
            re.destroy();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            tutupStore(rs);
        }
        return daftar;
    }

    public Dokter ambilById(String idDokter) {
        Vector semua = ambilSemua();
        for (int i = 0; i < semua.size(); i++) {
            Dokter d = (Dokter) semua.elementAt(i);
            if (d.getIdDokter().equals(idDokter)) {
                return d;
            }
        }
        return null;
    }

    /**
     * Get first available doctor by specialization/poli.
     */
    public Dokter ambilBySpesialisasi(String spesialisasi) {
        Vector semua = ambilSemua();
        for (int i = 0; i < semua.size(); i++) {
            Dokter d = (Dokter) semua.elementAt(i);
            if (d.getSpesialisasi().equals(spesialisasi)) {
                return d;
            }
        }
        return null;
    }

    private void tambahRecord(RecordStore rs, Dokter d) throws Exception {
        byte[] data = serialize(d);
        rs.addRecord(data, 0, data.length);
    }

    private byte[] serialize(Dokter d) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.writeUTF(d.getIdDokter());
        dos.writeUTF(d.getNama());
        dos.writeUTF(d.getSpesialisasi());
        dos.writeUTF(d.getHariPraktek());
        dos.writeUTF(d.getJamPraktek());
        dos.close();
        return baos.toByteArray();
    }

    private Dokter deserialize(byte[] data) throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        DataInputStream dis = new DataInputStream(bais);
        Dokter d = new Dokter(
            dis.readUTF(),
            dis.readUTF(),
            dis.readUTF(),
            dis.readUTF(),
            dis.readUTF()
        );
        dis.close();
        return d;
    }

    private void tutupStore(RecordStore rs) {
        if (rs != null) {
            try { rs.closeRecordStore(); } catch (Exception e) {}
        }
    }
}
