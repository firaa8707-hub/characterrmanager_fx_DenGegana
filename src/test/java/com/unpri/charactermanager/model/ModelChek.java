package com.unpri.charactermanager.model;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

public class ModelChekTest {

    @Test
    void checkCharacterBehavior() {
        Character arjuna = new Character("Arjuna", CharacterType.WARRIOR, 5);
        check(arjuna.getName().equals("Arjuna"), "Nama karakter harus tersimpan");
        check(arjuna.getType() == CharacterType.WARRIOR, "Tipe karakter harus tersimpan");
        check(arjuna.getLevel() == 5, "Level awal harus tersimpan");
        check(arjuna.getHitPoints() == 150, "HP awal harus dihitung dari level");
        check(arjuna.getAttackPower() == 35, "Attack awal harus dihitung dari level");
        check(arjuna.isAlive(), "Karakter dengan HP positif harus hidup");

        arjuna.setLevel(7);
        check(arjuna.getHitPoints() == 170, "HP harus diperbarui saat level berubah");
        check(arjuna.getAttackPower() == 45, "Attack harus diperbarui saat level berubah");

        arjuna.setMana(25);
        check(arjuna.getMana() == 25, "Mana valid harus tersimpan");
        arjuna.setMana(-1);
        check(arjuna.getMana() == 25, "Mana negatif tidak boleh mengubah nilai");

        Character sameName = new Character("Arjuna", CharacterType.MAGE, 1);
        check(arjuna.equals(sameName), "Karakter dengan nama sama harus dianggap setara");
        check(arjuna.hashCode() == sameName.hashCode(), "Karakter setara harus memiliki hash yang sama");

        Character defeated = new Character(1, "Bima", CharacterType.HEALER, 1, 0, 10);
        check(!defeated.isAlive(), "Karakter dengan HP nol harus tidak hidup");

        expectIllegalArgument(
                () -> new Character("", CharacterType.MAGE, 1),
                "Nama kosong harus ditolak");
        expectIllegalArgument(
                () -> new Character("Merlin", null, 1),
                "Tipe null harus ditolak");
        expectIllegalArgument(
                () -> new Character("Merlin", CharacterType.MAGE, 0),
                "Level di bawah 1 harus ditolak");
        expectIllegalArgument(
                () -> new Character("Merlin", CharacterType.MAGE, 100),
                "Level di atas 99 harus ditolak");
        expectIllegalArgument(
                () -> arjuna.setLevel(0),
                "Perubahan level di bawah 1 harus ditolak");
    }

    @Test
    void checkCharacterManagerBehavior() {
        CharacterManager manager = new CharacterManager();
        check(manager.getAverageLevel() == 0, "Rata-rata manager kosong harus nol");
        check(manager.findStrongest() == null, "Manager kosong tidak memiliki karakter terkuat");
        check(!manager.removeCharacter("Tidak Ada"), "Penghapusan nama yang tidak ada harus gagal");

        Character arjuna = new Character("Arjuna", CharacterType.WARRIOR, 5);
        Character merlin = new Character("Merlin", CharacterType.MAGE, 3);
        Character bima = new Character("Bima", CharacterType.HEALER, 8);

        check(manager.addCharacter(arjuna), "Karakter baru harus bisa ditambahkan");
        check(manager.addCharacter(merlin), "Karakter kedua harus bisa ditambahkan");
        check(manager.addCharacter(bima), "Karakter ketiga harus bisa ditambahkan");
        check(!manager.addCharacter(new Character("Arjuna", CharacterType.ARCHER, 2)),
                "Nama duplikat harus ditolak");

        check(manager.getTotalCharacters() == 3, "Jumlah karakter harus sesuai");
        check(manager.findByName("Merlin") == merlin, "Karakter harus bisa dicari berdasarkan nama");
        check(manager.isNameTaken("arjuna"), "Pemeriksaan nama harus mengabaikan kapitalisasi");
        check(manager.findByType(CharacterType.MAGE).size() == 1,
                "Filter tipe harus mengembalikan karakter yang sesuai");
        check(Math.abs(manager.getAverageLevel() - (16.0 / 3.0)) < 0.000001,
                "Rata-rata level harus dihitung dengan benar");
        check(manager.findStrongest() == bima, "Karakter dengan attack tertinggi harus ditemukan");

        ArrayList<Character> copy = manager.getAllCharacters();
        copy.clear();
        check(manager.getTotalCharacters() == 3, "Daftar yang dikembalikan harus berupa salinan");

        check(manager.removeCharacter("Merlin"), "Karakter yang ada harus bisa dihapus");
        check(manager.findByName("Merlin") == null, "Karakter terhapus tidak boleh ditemukan");
        check(manager.getTotalCharacters() == 2, "Jumlah harus diperbarui setelah penghapusan");
    }

    private void expectIllegalArgument(Runnable action, String message) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(message);
    }

    private void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}