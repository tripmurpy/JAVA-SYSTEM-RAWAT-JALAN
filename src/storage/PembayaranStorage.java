package storage;

import java.io.*;
import java.util.Vector;
import javax.microedition.rms.*;
import model.Pembayaran;
import model.HasilPeriksa;
import model.Antrian;
import model.Pasien;
import model.Dokter;

/**
 * RMS storage for Pembayaran (payment) records.
 * Stores payment data with references to HasilPeriksa/Antrian by ID.
 */
public class PembayaranStorage {
    private static final String STORE_NAME = "pembayaran";

    public PembayaranStorage() {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(STORE_NAME, true);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            tutupStore(rs);
        }
    }

    public void simpan(Pembayaran p) {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(STORE_NAME, true);
            byte[] data = serialize(p);
            rs.addRecord(data, 0, data.length);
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

    public void update(Pembayaran pembayaran) {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(STORE_NAME, false);
            RecordEnumeration re = rs.enumerateRecords(null, null, false);
            while (re.hasNextElement()) {
                int recordId = re.nextRecordId();
                byte[] data = rs.getRecord(recordId);
                Pembayaran existing = deserialize(data);
                if (existing.getIdPembayaran().equals(pembayaran.getIdPembayaran())) {
                    byte[] newData = serialize(pembayaran);
                    rs.setRecord(recordId, newData, 0, newData.length);
                    break;
                }
            }
            re.destroy();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            tutupStore(rs);
        }
    }

    public Pembayaran ambilById(String idPembayaran) {
        Vector semua = ambilSemua();
        for (int i = 0; i < semua.size(); i++) {
            Pembayaran p = (Pembayaran) semua.elementAt(i);
            if (p.getIdPembayaran().equals(idPembayaran)) {
                return p;
            }
        }
        return null;
    }

    public Pembayaran ambilByAntrianId(String idAntrian) {
        Vector semua = ambilSemua();
        for (int i = 0; i < semua.size(); i++) {
            Pembayaran p = (Pembayaran) semua.elementAt(i);
            if (p.getHasilPeriksa() != null
                && p.getHasilPeriksa().getAntrian() != null
                && p.getHasilPeriksa().getAntrian().getIdAntrian().equals(idAntrian)) {
                return p;
            }
        }
        return null;
    }

    private byte[] serialize(Pembayaran p) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.writeUTF(p.getIdPembayaran());
        // Store antrian ID reference
        String antrianId = "";
        if (p.getHasilPeriksa() != null && p.getHasilPeriksa().getAntrian() != null) {
            antrianId = p.getHasilPeriksa().getAntrian().getIdAntrian();
        }
        dos.writeUTF(antrianId);
        // Store diagnosa & resep from HasilPeriksa
        String diagnosa = "";
        String resep = "";
        if (p.getHasilPeriksa() != null) {
            diagnosa = p.getHasilPeriksa().getDiagnosa() != null ? p.getHasilPeriksa().getDiagnosa() : "";
            resep = p.getHasilPeriksa().getResepObat() != null ? p.getHasilPeriksa().getResepObat() : "";
        }
        dos.writeUTF(diagnosa);
        dos.writeUTF(resep);
        dos.writeDouble(p.getTotalBiaya());
        dos.writeUTF(p.getMetodePembayaran() != null ? p.getMetodePembayaran() : "");
        dos.writeBoolean(p.isStatusLunas());
        dos.close();
        return baos.toByteArray();
    }

    private Pembayaran deserialize(byte[] data) throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        DataInputStream dis = new DataInputStream(bais);

        String idPembayaran = dis.readUTF();
        String antrianId = dis.readUTF();
        String diagnosa = dis.readUTF();
        String resep = dis.readUTF();
        double totalBiaya = dis.readDouble();
        String metode = dis.readUTF();
        boolean lunas = dis.readBoolean();

        // Build stub objects
        Antrian stubAntrian = new Antrian();
        stubAntrian.setIdAntrian(antrianId);

        HasilPeriksa hp = new HasilPeriksa();
        hp.setIdHasil("HP-" + idPembayaran);
        hp.setAntrian(stubAntrian);
        hp.setDiagnosa(diagnosa);
        hp.setResepObat(resep);

        Pembayaran p = new Pembayaran(idPembayaran, hp, totalBiaya, metode, lunas);
        dis.close();
        return p;
    }

    private void tutupStore(RecordStore rs) {
        if (rs != null) {
            try { rs.closeRecordStore(); } catch (Exception e) {}
        }
    }
}
