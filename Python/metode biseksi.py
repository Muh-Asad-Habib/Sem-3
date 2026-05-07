import streamlit as st
import pandas as pd
import math
import re
from decimal import Decimal, getcontext
import io

# Atur presisi sangat tinggi untuk kalkulasi
getcontext().prec = 70

# --- Bagian Logika Perhitungan (Fungsi Helper) ---

def perbaiki_fungsi_hitung(func_str):
    """Membersihkan string fungsi untuk kalkulasi oleh eval()."""
    func_str = func_str.replace("^", "**").replace(" ", "")
    func_str = re.sub(r"(\d)(x)", r"\1*\2", func_str)
    func_str = re.sub(r"(x)(\d)", r"\1*\2", func_str)
    return func_str

def format_fungsi_tampil(func_str):
    """Mengonversi notasi Python (**) menjadi notasi matematika umum (^)."""
    return func_str.replace("**", "^")

# --- FUNGSI UTAMA YANG DIUBAH (LOGIKA ANGKA PENTING) ---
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
            nilai_suku = eval(suku_str, {"__builtins__": None}, safe_dict)
            total += nilai_suku
            suku_hasil_str_list.append(format_angka_penuh(nilai_suku))
        except Exception:
            langkah_perhitungan.append(f"  Gagal mengevaluasi suku '{suku_str}'.")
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

# --- Logika Inti Metode Bagi Dua ---
def metode_biseksi(func_str, a_str, b_str, tol_str, max_iter=100):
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

    fa_awal, langkah_fa_awal = jelaskan_evaluasi_per_suku(func_str_clean, a, var_name='a')
    fb_awal, langkah_fb_awal = jelaskan_evaluasi_per_suku(func_str_clean, b, var_name='b')

    produk_awal = None
    if fa_awal is not None and fb_awal is not None:
        produk_awal = fa_awal * fb_awal

    hasil_awal = {
        "fa": fa_awal, "fb": fb_awal, "produk": produk_awal,
        "langkah_fa": langkah_fa_awal, "langkah_fb": langkah_fb_awal
    }

    if fa_awal is None or fb_awal is None:
        return None, "Gagal menghitung f(a) atau f(b) awal. Cek kembali penulisan fungsi Anda.", None, None, None, hasil_awal

    if produk_awal >= 0:
        return None, "Kondisi f(a) * f(b) < 0 tidak terpenuhi. Metode biseksi tidak dapat dilanjutkan.", None, None, None, hasil_awal

    fa = fa_awal
    c, fc = a, fa

    for i in range(1, max_iter + 1):
        galat = abs(b - a)
        if galat < toleransi:
            langkah_terakhir = {"nomor": i, "a": a, "b": b, "galat": galat, "toleransi": toleransi}
            break

        c = (a + b) / 2
        fc, langkah_fc = jelaskan_evaluasi_per_suku(func_str_clean, c, var_name='c')

        if fc is None:
            return None, "Gagal menghitung f(c) pada iterasi.", None, None, None, hasil_awal

        produk_test = fa * fc
        keputusan = "b = c" if produk_test < 0 else "a = c"

        riwayat_iterasi.append({
            "nomor": i, "a": a, "b": b, "c": c, "fc": fc, "galat": galat,
            "langkah_fc": langkah_fc, "produk_test": produk_test, "fa_saat_ini": fa,
            "keputusan": keputusan
        })

        data_ringkasan.append({
            "Iterasi": i, "a": format_angka_penuh(a), "b": format_angka_penuh(b), "c": format_angka_penuh(c),
            "f(c)": format_angka_penuh(fc), "|a-b|": format_angka_penuh(galat),
        })

        if produk_test < 0:
            b = c
        else:
            a = c
            fa, _ = jelaskan_evaluasi_per_suku(func_str_clean, a, var_name='a')

    hasil_akhir = {
        "perkiraan_akar": format_angka_penuh(c), "f(akar)": format_angka_penuh(fc),
        "iterasi_selesai": len(riwayat_iterasi), "galat_akhir": format_angka_penuh(abs(b-a))
    }
    return data_ringkasan, None, hasil_akhir, riwayat_iterasi, langkah_terakhir, hasil_awal

# --- Antarmuka Web Streamlit ---
st.set_page_config(page_title="Kalkulator Metode Biseksi", layout="wide", initial_sidebar_state="collapsed")
st.title("🔢 Kalkulator Metode Biseksi")
st.markdown("Aplikasi untuk menemukan akar persamaan `f(x) = 0` dengan rincian perhitungan presisi tinggi, disajikan secara rapi dan mudah dipahami.")

with st.container(border=True):
    st.header("1. 📝 Tentukan Persamaan dan Parameter Awal")
    with st.form(key="form_biseksi"):
        fungsi_input = st.text_input("Langkah 1: Masukkan Persamaan f(x)", value="x^3 - 2*x^2 + 3*x - 5")

        kol1, kol2, kol3 = st.columns(3)
        with kol1:
            a_input = st.text_input("Langkah 2: Tentukan Batas Bawah (a)", "1")
        with kol2:
            b_input = st.text_input("Langkah 2: Tentukan Batas Atas (b)", "2")
        with kol3:
            tol_input = st.text_input("Langkah 3: Tentukan Toleransi Galat (e)", "1e-20")

        tombol_submit = st.form_submit_button(label="🚀 Hitung Akar", use_container_width=True)

if tombol_submit:
    data_ringkasan, pesan_galat, hasil, riwayat_iterasi, langkah_terakhir, hasil_awal = metode_biseksi(fungsi_input, a_input, b_input, tol_input)

    with st.container(border=True):
        st.header("2. ✅ Validasi Interval Awal")
        st.markdown(f"Pengecekan apakah syarat **f(a) * f(b) < 0** terpenuhi untuk fungsi `f(x) = {format_fungsi_tampil(fungsi_input)}` pada interval `[{a_input}, {b_input}]`.")

        if hasil_awal:
            fa_str = format_angka_penuh(hasil_awal['fa']) if hasil_awal.get('fa') is not None else "Gagal Hitung"
            fb_str = format_angka_penuh(hasil_awal['fb']) if hasil_awal.get('fb') is not None else "Gagal Hitung"
            produk_str = format_angka_penuh(hasil_awal['produk']) if hasil_awal.get('produk') is not None else "Gagal Hitung"

            with st.expander(f"Lihat Rincian Perhitungan f(a) = f({a_input})"):
                if hasil_awal.get('langkah_fa'):
                    st.text("\n".join(hasil_awal['langkah_fa']))
                else:
                    st.warning("Gagal memuat rincian perhitungan untuk f(a).")

            with st.expander(f"Lihat Rincian Perhitungan f(b) = f({b_input})"):
                if hasil_awal.get('langkah_fb'):
                    st.text("\n".join(hasil_awal['langkah_fb']))
                else:
                    st.warning("Gagal memuat rincian perhitungan untuk f(b).")

            st.markdown("---")
            st.markdown("#### Ringkasan Validasi")

            st.code(f"f(a) = f({a_input}) = {fa_str}\nf(b) = f({b_input}) = {fb_str}\n\nf(a) * f(b) = ({fa_str}) * ({fb_str})\n            = {produk_str}", language="text")

            if hasil_awal.get('produk') is not None:
                if hasil_awal['produk'] < 0:
                    st.success("✔ SYARAT TERPENUHI. Karena hasil perkalian negatif, akar pasti ada di antara a dan b.")
                else:
                    st.error("❌ SYARAT TIDAK TERPENUHI. Hasil perkalian positif. Silakan pilih interval [a, b] yang berbeda.")

    if pesan_galat and not hasil:
        st.error(f"**Terjadi Kesalahan:** {pesan_galat}")

    if hasil:
        with st.container(border=True):
            st.header("3. 🎯 Hasil Akhir")
            st.success(f"**Akar Persamaan Ditemukan!**")
            st.markdown("#### Perkiraan Akar (c)")
            st.code(f"{hasil['perkiraan_akar']}", language="text")

            kol1, kol2, kol3 = st.columns(3)
            kol1.metric("Nilai f(c) Terakhir", hasil['f(akar)'])
            kol2.metric("Total Iterasi", str(hasil['iterasi_selesai']))
            kol3.metric("Galat Akhir |a-b|", hasil['galat_akhir'])

        with st.container(border=True):
            st.header("4. 📊 Tabel Ringkasan dan Ekspor")
            df = pd.DataFrame(data_ringkasan)
            st.dataframe(df, use_container_width=True)

            csv_data = df.to_csv(index=False).encode('utf-8')
            output = io.BytesIO()
            with pd.ExcelWriter(output, engine='xlsxwriter') as writer:
                df.to_excel(writer, index=False, sheet_name='Iterasi Biseksi')
                workbook  = writer.book
                worksheet = writer.sheets['Iterasi Biseksi']
                text_format = workbook.add_format({'num_format': '@'})
                worksheet.set_column('A:F', 45, text_format)
            excel_data = output.getvalue()

            col_unduh1, col_unduh2 = st.columns(2)
            col_unduh1.download_button(label="📥 Unduh sebagai CSV", data=csv_data, file_name="hasil_biseksi.csv", mime="text/csv", use_container_width=True)
            col_unduh2.download_button(label="📥 Unduh sebagai Excel (Presisi Penuh)", data=excel_data, file_name="hasil_biseksi_presisi_penuh.xlsx", mime="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", use_container_width=True)

        with st.container(border=True):
            st.header("5. ⚙️ Rincian Proses Iterasi")
            st.info("Klik pada setiap iterasi untuk melihat detail perhitungannya, sesuai alur di papan tulis.")

            for iter_data in riwayat_iterasi:
                with st.expander(f"🔵 **Iterasi {iter_data['nomor']}** | Interval: `[{format_angka_penuh(iter_data['a'])}, {format_angka_penuh(iter_data['b'])}]`"):
                    a, b, c, fc, galat, fa = (
                        format_angka_penuh(iter_data[key]) for key in ['a', 'b', 'c', 'fc', 'galat', 'fa_saat_ini']
                    )

                    st.markdown(r"##### Langkah 4: Cek Kondisi Berhenti")
                    st.code(f"|a - b| = |{a} - {b}| = {galat}\nCek: Apakah {galat} < {tol_input}? Jawab: TIDAK", language="text")

                    st.markdown(r"##### Langkah 5: Hitung Nilai Tengah (c)")
                    st.latex(r"c = \frac{a + b}{2} = \frac{" + a + r" + " + b + r"}{2} = " + c)

                    st.markdown(r"##### Langkah 6: Hitung Nilai f(c)")
                    st.text("\n".join(iter_data['langkah_fc']))

                    st.markdown(r"##### Langkah 7: Tentukan Interval Berikutnya")
                    st.code(f"f(a) = {fa}\n"
                            f"f(c) = {fc}", language="text")

                    tanda_str = "(+) > 0" if iter_data['produk_test'] >= 0 else "(-) < 0"
                    st.code(f"f(a) * f(c) = {tanda_str}", language="text")

                    if iter_data['produk_test'] < 0:
                        st.success(f"Hasilnya NEGATIF ({tanda_str}), maka interval selanjutnya adalah [a, c] -> b = c")
                    else:
                        st.warning(f"Hasilnya POSITIF ({tanda_str}), maka interval selanjutnya adalah [c, b] -> a = c")

            if langkah_terakhir:
                with st.expander(f"🏁 **Pengecekan Terakhir (Awal Iterasi {langkah_terakhir['nomor']})**", expanded=True):
                    a_str, b_str, galat_str = (format_angka_penuh(v) for v in [langkah_terakhir['a'], langkah_terakhir['b'], langkah_terakhir['galat']])
                    st.markdown(r"##### Langkah 4: Cek Kondisi Berhenti")
                    st.code(f"Interval saat ini: a = {a_str}, b = {b_str}\nHitung galat: |a - b| = {galat_str}", language="text")
                    st.success(f"✔ BERHENTI. Iterasi dihentikan karena galat ({galat_str}) sudah lebih kecil dari toleransi ({tol_input}).")