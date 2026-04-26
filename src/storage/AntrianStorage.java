package storage;

import java.io.*;
import java.util.Vector;
import javax.microedition.rms.*;
import model.Antrian;
import model.Pasien;
import model.Dokter;

public class AntrianStorage {
    private static final String STORE_NAME = "antrian";

    public AntrianStorage() {
        // Pastikan RecordStore ada
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(STORE_NAME, true);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            tutupStore(rs);
        }
    }

    public void simpan(Antrian a) {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(STORE_NAME, true);
            byte[] data = serialize(a);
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

    public void update(Antrian antrian) {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore(STORE_NAME, false);
            RecordEnumeration re = rs.enumerateRecords(null, null, false);
            while (re.hasNextElement()) {
                int recordId = re.nextRecordId();
                byte[] data = rs.getRecord(recordId);
                Antrian existing = deserialize(data);
                if (existing.getIdAntrian().equals(antrian.getIdAntrian())) {
                    byte[] newData = serialize(antrian);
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

    // Serialize: simpan idPasien & idDokter sebagai String (bukan objek penuh)
    private byte[] serialize(Antrian a) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.writeUTF(a.getIdAntrian());
        dos.writeUTF(a.getPasien().getIdPasien());
        dos.writeUTF(a.getDokter().getIdDokter());
        dos.writeUTF(a.getTanggal());
        dos.writeInt(a.getNoUrut());
        dos.writeUTF(a.getStatus());
        dos.close();
        return baos.toByteArray();
    }

    // Deserialize: buat stub Pasien & Dokter dengan ID saja
    // Service layer akan resolve ke objek penuh
    private Antrian deserialize(byte[] data) throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        DataInputStream dis = new DataInputStream(bais);

        String idAntrian = dis.readUTF();
        String idPasien = dis.readUTF();
        String idDokter = dis.readUTF();
        String tanggal = dis.readUTF();
        int noUrut = dis.readInt();
        String status = dis.readUTF();

        // Buat stub objek — hanya ID yang terisi
        Pasien stubPasien = new Pasien();
        stubPasien.setIdPasien(idPasien);

        Dokter stubDokter = new Dokter();
        stubDokter.setIdDokter(idDokter);

        Antrian a = new Antrian(idAntrian, stubPasien, stubDokter, tanggal, noUrut, status);
        dis.close();
        return a;
    }

    private void tutupStore(RecordStore rs) {
        if (rs != null) {
            try { rs.closeRecordStore(); } catch (Exception e) {}
        }
    }
}
