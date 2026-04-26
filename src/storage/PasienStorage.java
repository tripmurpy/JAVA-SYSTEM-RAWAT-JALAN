package storage;

import java.io.*;
import java.util.Vector;
import javax.microedition.rms.*;
import model.Pasien;

public class PasienStorage {
    private static final String STORE_NAME = "pasien";

    public PasienStorage() {
        seedJikaBelumAda();
    }

    private void seedJikaBelumAda() {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(STORE_NAME, true);
            if (rs.getNumRecords() == 0) {
                tambahRecord(rs, new Pasien("P001", "Budi Santoso", "081234567890", "Jl. Merdeka 10", "1985-03-15", "Tidak ada", "A"));
                tambahRecord(rs, new Pasien("P002", "Siti Nurhaliza", "082345678901", "Jl. Sudirman 25", "1990-07-22", "Penisilin", "B"));
                tambahRecord(rs, new Pasien("P003", "Ahmad Dahlan", "083456789012", "Jl. Diponegoro 5", "1978-11-08", "Tidak ada", "O"));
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

    public Pasien ambilById(String idPasien) {
        Vector semua = ambilSemua();
        for (int i = 0; i < semua.size(); i++) {
            Pasien p = (Pasien) semua.elementAt(i);
            if (p.getIdPasien().equals(idPasien)) {
                return p;
            }
        }
        return null;
    }

    private void tambahRecord(RecordStore rs, Pasien p) throws Exception {
        byte[] data = serialize(p);
        rs.addRecord(data, 0, data.length);
    }

    private byte[] serialize(Pasien p) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.writeUTF(p.getIdPasien());
        dos.writeUTF(p.getNama());
        dos.writeUTF(p.getNoTelepon());
        dos.writeUTF(p.getAlamat());
        dos.writeUTF(p.getTanggalLahir());
        dos.writeUTF(p.getRiwayatAlergi());
        dos.writeUTF(p.getGolonganDarah());
        dos.close();
        return baos.toByteArray();
    }

    private Pasien deserialize(byte[] data) throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        DataInputStream dis = new DataInputStream(bais);
        Pasien p = new Pasien(
            dis.readUTF(),
            dis.readUTF(),
            dis.readUTF(),
            dis.readUTF(),
            dis.readUTF(),
            dis.readUTF(),
            dis.readUTF()
        );
        dis.close();
        return p;
    }

    private void tutupStore(RecordStore rs) {
        if (rs != null) {
            try { rs.closeRecordStore(); } catch (Exception e) {}
        }
    }
}
