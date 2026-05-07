import streamlit as st
import pandas as pd
import math
import re
from decimal import Decimal, getcontext
import io

# Atur presisi sangat tinggi untuk kalkulasi
getcontext().prec = 70

# --- Bagian Logika Perhitungan (Fungsi Helper) ---
# --- TIDAK ADA PERUBAHAN PADA BLOK INI ---

def perbaiki_fungsi_hitung(func_str):
    """Membersihkan string fungsi untuk kalkulasi oleh eval()."""
    func_str = func_str.replace("^", "**").replace(" ", "")
    # Menangani kasus seperti "2x" menjadi "2*x"
    func_str = re.sub(r"(\d)(x)", r"\1*\2", func_str)
    # Menangani kasus seperti "x(" menjadi "x*("
    func_str = re.sub(r"(x)(\()", r"\1*\2", func_str)
    # Menangani kasus seperti "3x"
    func_str = re.sub(r"(x)(\d)", r"\1*\2", func_str)
    return func_str

def format_fungsi_tampil(func_str):
    """Mengonversi notasi Python (**) menjadi notasi matematika umum (^)."""
    return func_str.replace("**", "^")

def format_angka_penuh(d):
    if d is None: return "N/A"
    if d == 0: return "0"

    # 1. Konversi ke string presisi tinggi
    s = "{:.60f}".format(d)
    sign = "-" if s.startswith("-") else ""
    s = s[1:] if s.startswith("-") else s

    if "." in s:
        int_part, frac_part = s.split(".")
    else:
        int_part, frac_part = s, ""

    target_sig_figs = 9

    # Logika Potong Digit (9 Angka Penting)
    if int(int_part) != 0:
        len_int = len(int_part)
        sisa_kuota = target_sig_figs - len_int
        if sisa_kuota > 0:
            result = f"{int_part}.{frac_part[:sisa_kuota]}"
        else:
            result = int_part
    else:
        leading_zeros = 0
        for char in frac_part:
            if char == '0': leading_zeros += 1
            else: break
        panjang_ambil = leading_zeros + target_sig_figs
        result = f"0.{frac_part[:panjang_ambil]}"

    # Gabungkan tanda
    final_str = f"{sign}{result}"

    # --- BAGIAN PERBAIKAN: Hilangkan 0 di belakang ---
    if "." in final_str:
        final_str = final_str.rstrip('0').rstrip('.')

    return final_str

def jelaskan_evaluasi_per_suku(expr_str_hitung, x_value, var_name='c'):
    """
    Mengevaluasi ekspresi dan mengembalikan hasil serta rincian per suku
    (Format disederhanakan agar mirip tulisan tangan).
    """
    x = Decimal(x_value)
    langkah_perhitungan = []
    safe_dict = {'x': x, 'math': math}

    expr_str_tampil = format_fungsi_tampil(expr_str_hitung)
    expr_substitusi_full = expr_str_tampil.replace("x", f"({format_angka_penuh(x)})")
    langkah_perhitungan.append(f"f({var_name}) = {expr_substitusi_full}")

    expr_plus_minus = expr_str_hitung.replace('-', '+-')
    suku_suku = [s for s in expr_plus_minus.split('+') if s]

    total = Decimal(0)
    suku_hasil_str_list = []

    for suku_str in suku_suku:
        try:
            suku_eval_str = suku_str.replace('x', f"Decimal('{x_value}')")
            nilai_suku = eval(suku_eval_str, {"__builtins__": None}, {'Decimal': Decimal, 'math': math})
            total += nilai_suku
            suku_hasil_str_list.append(format_angka_penuh(nilai_suku))
        except Exception as e:
            langkah_perhitungan.append(f"  Gagal mengevaluasi suku '{suku_str}': {e}")
            return None, langkah_perhitungan

    baris_hasil_suku = ""
    for i, s_hasil in enumerate(suku_hasil_str_list):
        if i == 0:
            baris_hasil_suku += s_hasil
        elif s_hasil.startswith('-'):
            baris_hasil_suku += f" - {s_hasil[1:]}"
        else:
            baris_hasil_suku += f" + {s_hasil}"

    langkah_perhitungan.append(f"      = {baris_hasil_suku}")
    langkah_perhitungan.append(f"f({var_name}) = {format_angka_penuh(total)}")

    return total, langkah_perhitungan

# --- Logika Inti Metode Regulasi Falsi ---
# --- TIDAK ADA PERUBAHAN PADA FUNGSI INI ---
def metode_regulasi_falsi(func_str, a_str, b_str, tol_str, max_iter=100):
    riwayat_iterasi = []
    data_ringkasan = []
    langkah_terakhir = {}
    hasil_awal = {}

    try:
        a = Decimal(a_str)
        b = Decimal(b_str)
        toleransi = Decimal(tol_str)
    except Exception as e:
        return None, f"Input tidak valid: {e}", None, None, None, None

    func_str_clean = perbaiki_fungsi_hitung(func_str)

    # Langkah 2: Hitung f(a) dan f(b) awal
    fa, langkah_fa_awal = jelaskan_evaluasi_per_suku(func_str_clean, a, var_name='a')
    fb, langkah_fb_awal = jelaskan_evaluasi_per_suku(func_str_clean, b, var_name='b')

    produk_awal = None
    if fa is not None and fb is not None:
        produk_awal = fa * fb

    hasil_awal = {
        "fa": fa, "fb": fb, "produk": produk_awal,
        "langkah_fa": langkah_fa_awal, "langkah_fb": langkah_fb_awal
    }

    if fa is None or fb is None:
        return None, "Gagal menghitung f(a) atau f(b) awal. Cek kembali penulisan fungsi Anda.", None, None, None, hasil_awal

    # Langkah 2 (lanjutan): Cek f(a) * f(b) < 0
    if produk_awal >= 0:
        return None, "Kondisi f(a) * f(b) < 0 tidak terpenuhi. Metode Regulasi Falsi tidak dapat dilanjutkan.", None, None, None, hasil_awal

    c, fc = a, fa

    for i in range(1, max_iter + 1):
        try:
            c_calc_num = fb * (a - b)
            c_calc_den = fa - fb

            if abs(c_calc_den) < Decimal('1e-70'):
                return None, f"Pembagi f(a) - f(b) menjadi nol pada iterasi {i}. Iterasi dihentikan.", None, None, None, hasil_awal

            c = b - (c_calc_num / c_calc_den)

            langkah_c = [
                f"c = b - (f(b) * (a - b)) / (f(a) - f(b))",
                f"  = {format_angka_penuh(b)} - ({format_angka_penuh(fb)} * ({format_angka_penuh(a)} - {format_angka_penuh(b)})) / ({format_angka_penuh(fa)} - {format_angka_penuh(fb)})",
                f"  = {format_angka_penuh(b)} - ({format_angka_penuh(c_calc_num)}) / ({format_angka_penuh(c_calc_den)})",
                f"  = {format_angka_penuh(b)} - ({format_angka_penuh(c_calc_num / c_calc_den)})",
                f"c = {format_angka_penuh(c)}"
            ]
        except Exception as e:
            return None, f"Gagal menghitung 'c' pada iterasi {i}: {e}", None, None, None, hasil_awal

        fc, langkah_fc = jelaskan_evaluasi_per_suku(func_str_clean, c, var_name='c')

        if fc is None:
            return None, "Gagal menghitung f(c) pada iterasi.", None, None, None, hasil_awal

        galat_fc = abs(fc)

        data_ringkasan.append({
            "Iterasi": i,
            "a": format_angka_penuh(a), "f(a)": format_angka_penuh(fa),
            "b": format_angka_penuh(b), "f(b)": format_angka_penuh(fb),
            "c": format_angka_penuh(c), "f(c)": format_angka_penuh(fc),
            "|f(c)|": format_angka_penuh(galat_fc),
        })

        produk_test = fa * fc

        riwayat_iterasi.append({
            "nomor": i, "a": a, "b": b, "c": c, "fa": fa, "fb": fb, "fc": fc,
            "langkah_c": langkah_c, "langkah_fc": langkah_fc,
            "produk_test": produk_test, "keputusan": "", "galat_fc": galat_fc
        })

        if galat_fc < toleransi:
            langkah_terakhir = {"status": "sukses", "nomor": i, "c": c, "fc": fc, "galat_fc": galat_fc, "toleransi": toleransi}
            riwayat_iterasi[-1]["keputusan"] = "Selesai, |f(c)| < e"
            break

        if produk_test < 0:
            b = c
            fb = fc
            riwayat_iterasi[-1]["keputusan"] = "f(a) * f(c) < 0, maka b = c dan f(b) = f(c)"
        else:
            a = c
            fa = fc
            riwayat_iterasi[-1]["keputusan"] = "f(a) * f(c) > 0, maka a = c dan f(a) = f(c)"

        if i == max_iter:
            langkah_terakhir = {"status": "max_iter", "nomor": i, "c": c, "fc": fc, "galat_fc": galat_fc, "toleransi": toleransi}

    hasil_akhir = {
        "perkiraan_akar": format_angka_penuh(c), "f(akar)": format_angka_penuh(fc),
        "iterasi_selesai": len(riwayat_iterasi), "galat_akhir_fc": format_angka_penuh(galat_fc)
    }
    return data_ringkasan, None, hasil_akhir, riwayat_iterasi, langkah_terakhir, hasil_awal

# --- Antarmuka Web Streamlit ---
# --- TAMPILAN DI-REFRESH DENGAN IKON & GAYA BARU ---

st.set_page_config(page_title="Kalkulator Regulasi Falsi", layout="wide", initial_sidebar_state="collapsed")
st.title("Kalkulator Presisi Tinggi: Metode Regulasi Falsi ⚖️")
st.markdown("Temukan akar `f(x) = 0` dengan visualisasi langkah-demi-langkah yang interaktif.")

# --- BAGIAN 1: INPUT (IKON BARU) ---
with st.container(border=True):
    st.header("🎛️ :: Parameter & Persamaan")
    st.markdown("Masukkan fungsi, rentang `[a, b]`, dan toleransi galat `(e)` untuk memulai.")
    with st.form(key="form_regulasi_falsi"):
        fungsi_input = st.text_input("Langkah 1: Masukkan Persamaan f(x)", value="x^3 - x - 2")

        kol1, kol2, kol3 = st.columns(3)
        with kol1:
            a_input = st.text_input("Langkah 2: Batas Bawah (a)", "1")
        with kol2:
            b_input = st.text_input("Langkah 2: Batas Atas (b)", "2")
        with kol3:
            tol_input = st.text_input("Langkah 3: Toleransi Galat (e)", "1e-20")

        tombol_submit = st.form_submit_button(label="🚀 Hitung Akar", use_container_width=True)

if tombol_submit:
    data_ringkasan, pesan_galat, hasil, riwayat_iterasi, langkah_terakhir, hasil_awal = metode_regulasi_falsi(fungsi_input, a_input, b_input, tol_input)

    # --- BAGIAN 2: VALIDASI (IKON BARU & LEBIH JELAS) ---
    with st.container(border=True):
        st.header("🔎 :: Validasi Interval Awal")
        st.markdown(f"Pengecekan syarat **f(a) * f(b) < 0** untuk `f(x) = {format_fungsi_tampil(fungsi_input)}`.")

        if hasil_awal:
            fa_str = format_angka_penuh(hasil_awal['fa']) if hasil_awal.get('fa') is not None else "Gagal Hitung"
            fb_str = format_angka_penuh(hasil_awal['fb']) if hasil_awal.get('fb') is not None else "Gagal Hitung"
            produk_str = format_angka_penuh(hasil_awal['produk']) if hasil_awal.get('produk') is not None else "Gagal Hitung"

            # Menggunakan Kolom (seperti V1.5) karena lebih rapi
            col_val_1, col_val_2 = st.columns(2)
            with col_val_1:
                st.markdown(f"#### Perhitungan f(a)")
                st.code(f"f({a_input}) = {fa_str}", language="text")
                with st.expander("Lihat Rincian Kalkulasi f(a)"):
                    if hasil_awal.get('langkah_fa'):
                        st.text("\n".join(hasil_awal['langkah_fa']))
                    else:
                        st.warning("Gagal memuat rincian f(a).")

            with col_val_2:
                st.markdown(f"#### Perhitungan f(b)")
                st.code(f"f({b_input}) = {fb_str}", language="text")
                with st.expander(f"Lihat Rincian Kalkulasi f(b)"):
                    if hasil_awal.get('langkah_fb'):
                        st.text("\n".join(hasil_awal['langkah_fb']))
                    else:
                        st.warning("Gagal memuat rincian f(b).")

            st.markdown("---")
            st.markdown("#### Keputusan Validasi")
            st.code(f"f(a) * f(b) = ({fa_str}) * ({fb_str})\n            = {produk_str}", language="text")

            if hasil_awal.get('produk') is not None:
                if hasil_awal['produk'] < 0:
                    st.success("✔️ SYARAT TERPENUHI (f(a) * f(b) < 0). Akar ada di dalam interval. Perhitungan dilanjutkan...")
                else:
                    st.error("❌ SYARAT GAGAL (f(a) * f(b) >= 0). Tidak ada jaminan akar di interval ini. Ubah nilai 'a' atau 'b'.")

    if pesan_galat and not hasil:
        st.error(f"**Terjadi Kesalahan Kritis:** {pesan_galat}")

    # --- BAGIAN 3, 4, 5 (IKON BARU & LEBIH INTERAKTIF) ---
    if hasil:
        # --- BAGIAN 3: HASIL AKHIR (IKON BARU) ---
        with st.container(border=True):
            st.header("🏆 :: Hasil Akhir Perhitungan")

            if langkah_terakhir.get("status") == "sukses":
                st.success(f"**Akar Persamaan Ditemukan!**")
            else:
                st.warning("**Batas Maksimum Iterasi Tercapai.**")

            st.markdown("##### 🔑 Perkiraan Akar (c) Terakhir")
            st.code(f"{hasil['perkiraan_akar']}", language="text")

            st.markdown("---")
            st.markdown("##### 🏁 Metrik Konvergensi")
            kol1, kol2, kol3 = st.columns(3)
            kol1.metric("Nilai f(c) Terakhir", hasil['f(akar)'], help="Nilai fungsi pada akar yang ditemukan. Idealnya mendekati nol.")
            kol2.metric("Total Iterasi", str(hasil['iterasi_selesai']), help="Jumlah langkah yang diperlukan untuk mencapai toleransi.")
            kol3.metric(f"Galat |f(c)| vs Toleransi (e)", f"{hasil['galat_akhir_fc']} < {tol_input}", help="Perbandingan antara galat akhir dan toleransi yang diinginkan.")


        # --- BAGIAN 4: TABEL (IKON BARU) ---
        with st.container(border=True):
            st.header("📈 :: Tabel Iterasi & Ekspor Data")
            df = pd.DataFrame(data_ringkasan)
            df = df[["Iterasi", "a", "f(a)", "b", "f(b)", "c", "f(c)", "|f(c)|"]]
            st.dataframe(df, use_container_width=True)
            st.caption("Gunakan scroll untuk melihat semua data. Semua angka disajikan dalam presisi penuh.")

            # Bagian Unduh tetap sama, sudah bagus
            csv_data = df.to_csv(index=False).encode('utf-8')
            output = io.BytesIO()
            with pd.ExcelWriter(output, engine='xlsxwriter') as writer:
                df.to_excel(writer, index=False, sheet_name='Iterasi Regulasi Falsi')
                workbook  = writer.book
                worksheet = writer.sheets['Iterasi Regulasi Falsi']
                text_format = workbook.add_format({'num_format': '@'})
                worksheet.set_column('A:H', 45, text_format)
            excel_data = output.getvalue()

            col_unduh1, col_unduh2 = st.columns(2)
            col_unduh1.download_button(label="📥 Unduh sebagai CSV", data=csv_data, file_name="hasil_regulasi_falsi.csv", mime="text/csv", use_container_width=True)
            col_unduh2.download_button(label="📥 Unduh sebagai Excel (Presisi Penuh)", data=excel_data, file_name="hasil_regulasi_falsi_presisi_penuh.xlsx", mime="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", use_container_width=True)

        # --- BAGIAN 5: RINCIAN (IKON BARU & LEBIH INTERAKTIF) ---
        with st.container(border=True):
            st.header("🔬 :: Rincian Perhitungan (Step-by-Step)")
            st.info("Buka setiap iterasi untuk melihat alur perhitungan yang detail.")

            for iter_data in riwayat_iterasi:
                iter_num = iter_data['nomor']
                is_last_iter = (iter_num == langkah_terakhir.get("nomor"))
                f_c_str = format_angka_penuh(iter_data['fc'])

                # --- Logika Judul Expander Interaktif ---
                expander_title = ""
                if is_last_iter and langkah_terakhir.get("status") == "sukses":
                    expander_title = f"✅ **Iterasi {iter_num} (SELESAI)** | f(c) ≈ {f_c_str}"
                elif is_last_iter and langkah_terakhir.get("status") == "max_iter":
                    expander_title = f"🏁 **Iterasi {iter_num} (BATAS MAKSIMUM)** | f(c) ≈ {f_c_str}"
                else:
                    expander_title = f"➡️ **Iterasi {iter_num}** | f(c) ≈ {f_c_str}"
                # --- Akhir Logika Judul ---

                with st.expander(expander_title, expanded=is_last_iter):
                    a, b, c, fa, fb, fc, galat_fc = (
                        format_angka_penuh(iter_data[key]) for key in ['a', 'b', 'c', 'fa', 'fb', 'fc', 'galat_fc']
                    )

                    st.markdown(r"##### Langkah 4: Hitung Nilai Taksiran Akar (c)")
                    st.latex(r"c = b - \frac{f(b) \cdot (a - b)}{f(a) - f(b)}")
                    st.text("\n".join(iter_data['langkah_c']))

                    st.markdown(r"##### Langkah 5: Hitung Nilai f(c)")
                    st.text("\n".join(iter_data['langkah_fc']))

                    st.markdown(r"##### Langkah 6: Cek Kondisi Berhenti")
                    st.code(f"|f(c)| = |{fc}| = {galat_fc}\nToleransi (e) = {tol_input}\n\nCek: Apakah {galat_fc} < {tol_input}?", language="text")

                    if is_last_iter and langkah_terakhir.get("status") == "sukses":
                        st.success(f"✔️ YA, BERHENTI. |f(c)| ({galat_fc}) sudah lebih kecil dari toleransi (e).")
                    else:
                        st.warning(f"❌ BELUM. |f(c)| ({galat_fc}) masih lebih besar dari toleransi (e). Lanjut ke Langkah 7.")

                        st.markdown(r"##### Langkah 7: Tentukan Interval Berikutnya")
                        st.code(f"f(a) = {fa}\nf(c) = {fc}", language="text")

                        tanda_str = "(+) > 0" if iter_data['produk_test'] >= 0 else "(-) < 0"
                        st.code(f"f(a) * f(c) = {tanda_str}", language="text")

                        if iter_data['produk_test'] < 0:
                            st.info(f"➡️ KEPUTUSAN: Hasilnya NEGATIF. Akar ada di [a, c]. Interval baru: b = c (b baru = {c}).")
                        else:
                            st.info(f"➡️ KEPUTUSAN: Hasilnya POSITIF. Akar ada di [c, b]. Interval baru: a = c (a baru = {c}).")

            if langkah_terakhir.get("status") == "max_iter":
                with st.expander(f"🏁 **Analisis Akhir: Batas Maksimum Iterasi Tercapai**", expanded=True):
                    st.error(f"Iterasi dihentikan karena telah mencapai batas maksimum ({langkah_terakhir['nomor']}). \nGalat |f(c)| terakhir adalah {format_angka_penuh(langkah_terakhir['galat_fc'])}, yang masih lebih besar dari toleransi {format_angka_penuh(langkah_terakhir['toleransi'])}.\n\n**Saran:** Coba naikkan batas iterasi (saat ini {langkah_terakhir['nomor']}) atau longgarkan toleransi (e).")