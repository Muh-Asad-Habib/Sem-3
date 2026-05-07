import streamlit as st
import pandas as pd
import sympy as sp
import re
import io
from decimal import Decimal, getcontext
import math

getcontext().prec = 70  # Presisi tinggi

# --- KONFIGURASI HALAMAN ---
st.set_page_config(page_title="Newton-Raphson + Export", layout="wide")

# --- FUNGSI FORMATTING ---
def bersihkan_input_sympy(func_str):
    if not func_str: return ""
    s = func_str.replace("^", "**").replace(" ", "")
    s = re.sub(r"(\d)([a-zA-Z])", r"\1*\2", s)
    s = re.sub(r"([a-zA-Z])(\d)", r"\1*\2", s)
    s = re.sub(r"([a-zA-Z])(\()", r"\1*\2", s)
    s = re.sub(r"(\))(\d)", r"\1*\2", s)
    return s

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

def format_fungsi_tampil(func_str):
    """Mengonversi notasi Python (**) menjadi notasi matematika umum (^)."""
    return func_str.replace("**", "^")

def jelaskan_evaluasi_detail(func_str_clean, val, label):
    """Evaluasi fungsi per suku menggunakan Decimal."""
    # Substitusi visual
    expr_str_tampil = format_fungsi_tampil(func_str_clean)
    expr_substitusi_full = expr_str_tampil.replace("x", f"({format_angka_penuh(val)})")

    hasil_text = f"{label} = {expr_substitusi_full}\n"

    # Hitung per suku menggunakan Decimal
    func_str_plus_minus = func_str_clean.replace('-', '+-')
    suku_suku = [s for s in func_str_plus_minus.split('+') if s]

    total = Decimal(0)
    suku_hasil_str_list = []

    for suku_str in suku_suku:
        try:
            suku_eval_str = suku_str.replace('x', f"Decimal('{str(val)}')")
            nilai_suku = eval(suku_eval_str, {"__builtins__": None}, {'Decimal': Decimal, 'math': math})
            total += nilai_suku
            suku_hasil_str_list.append(format_angka_penuh(nilai_suku))
        except Exception as e:
            return None, None

    # Susun baris per suku
    baris_hasil_suku = ""
    for i, s_hasil in enumerate(suku_hasil_str_list):
        if i == 0:
            baris_hasil_suku += s_hasil
        elif s_hasil.startswith('-'):
            baris_hasil_suku += f" - {s_hasil[1:]}"
        else:
            baris_hasil_suku += f" + {s_hasil}"

    hasil_text += f"      = {baris_hasil_suku}\n"
    hasil_text += f"{label} = {format_angka_penuh(total)}"

    return hasil_text, total

# --- LOGIKA UTAMA ---
def newton_raphson_auto(func_str, a_start_str, tol_str, max_iter=100):
    try:
        # Konversi ke Decimal
        a_decimal = Decimal(a_start_str)
        tol_decimal = Decimal(tol_str)

        # Bersihkan fungsi
        func_str_clean = bersihkan_input_sympy(func_str)

        # Gunakan SymPy hanya untuk mendapatkan turunan (simbolik)
        x = sp.symbols('x')
        f_expr = sp.sympify(func_str_clean)
        df_expr = sp.diff(f_expr, x)

        # Konversi turunan ke string untuk evaluasi Decimal
        df_str_clean = str(df_expr).replace("**", "**")

        tabel_data = []
        rincian_steps = []

        status = "max_iter"
        akar_akhir = a_start_str
        galat_akhir = "0"

        for i in range(1, max_iter + 1):
            # Hitung f(a) dan f'(a) menggunakan Decimal
            detail_fa_text, fa = jelaskan_evaluasi_detail(func_str_clean, a_decimal, f"f({format_angka_penuh(a_decimal)})")
            detail_fpa_text, fpa = jelaskan_evaluasi_detail(df_str_clean, a_decimal, f"f'({format_angka_penuh(a_decimal)})")

            if fa is None or fpa is None:
                return None, "Gagal menghitung f(a) atau f'(a)", None

            if fpa == 0:
                return None, f"Gagal: Turunan 0 di x={format_angka_penuh(a_decimal)}", None

            # Hitung b menggunakan Decimal
            pembagi = fa / fpa
            b_decimal = a_decimal - pembagi

            # Hitung f(b) dan f'(b) menggunakan Decimal (untuk cek error/langkah selanjutnya)
            detail_fb_text, fb = jelaskan_evaluasi_detail(func_str_clean, b_decimal, f"f({format_angka_penuh(b_decimal)})")
            detail_fpb_text, fpb = jelaskan_evaluasi_detail(df_str_clean, b_decimal, f"f'({format_angka_penuh(b_decimal)})")

            if fb is None or fpb is None:
                return None, "Gagal menghitung f(b) atau f'(b)", None

            galat = abs(fb)
            is_done = galat < tol_decimal

            tabel_data.append({
                "Iterasi": i,
                "a": format_angka_penuh(a_decimal),
                "f(a)": format_angka_penuh(fa),
                "f'(a)": format_angka_penuh(fpa),
                "b (Akar Baru)": format_angka_penuh(b_decimal),
                "f(b)": format_angka_penuh(fb),
                "|f(b)| (Error)": format_angka_penuh(galat)
            })

            calc_b_steps = [
                f"b = a - ( f(a) / f'(a) )",
                f"  = {format_angka_penuh(a_decimal)} - ( {format_angka_penuh(fa)} / {format_angka_penuh(fpa)} )",
                f"  = {format_angka_penuh(a_decimal)} - ( {format_angka_penuh(pembagi)} )",
                f"b = {format_angka_penuh(b_decimal)}"
            ]

            rincian_steps.append({
                "iterasi": i,
                "a": format_angka_penuh(a_decimal),
                "b": format_angka_penuh(b_decimal),
                "detail_fa": detail_fa_text,
                "detail_fpa": detail_fpa_text,
                "detail_fb": detail_fb_text,
                "detail_fpb": detail_fpb_text,
                "galat": format_angka_penuh(galat),
                "calc_b": calc_b_steps,
                "is_done": is_done
            })

            if is_done:
                status = "sukses"
                akar_akhir = format_angka_penuh(b_decimal)
                galat_akhir = format_angka_penuh(galat)
                break

            # Update untuk iterasi berikutnya
            a_decimal = b_decimal
            akar_akhir = format_angka_penuh(b_decimal)
            galat_akhir = format_angka_penuh(galat)

        return tabel_data, None, {
            "status": status,
            "iterasi": i,
            "akar": akar_akhir,
            "galat": galat_akhir,
            "steps": rincian_steps,
            "f_sym": sp.latex(f_expr),
            "df_sym": sp.latex(df_expr)
        }
    except Exception as e:
        return None, f"Error: {e}", None

# --- UI ---
st.title("Kalkulator Newton-Raphson (Bedah Rumus) ⚡")

with st.container(border=True):
    st.header("🎛️ :: Parameter")
    with st.form("nr_form"):
        f_in = st.text_input("Langkah 1: Fungsi f(x)", "x^3 - 2*x^2 + 3*x - 5")
        c1, c2 = st.columns(2)
        a_in = c1.text_input("Langkah 2: Awal (a)", "1.7")
        tol_in = c2.text_input("Langkah 3: Toleransi (e)", "0.00000001")
        submit = st.form_submit_button("🚀 Hitung & Bedah Rumus", use_container_width=True)

if submit:
    data, err, res = newton_raphson_auto(f_in, a_in, tol_in, 100)
    if err: st.error(err)
    else:
        # Hasil Turunan
        with st.container(border=True):
            st.header("🏆 :: Hasil Akhir")
            c1, c2 = st.columns(2)
            c1.latex(f"f(x) = {res['f_sym']}")
            c2.latex(f"f'(x) = {res['df_sym']}")

            # Hasil Akhir
            st.success(f"**Akar Ditemukan: {res['akar']}**")
            st.caption(f"Iterasi: {res['iterasi']} | Galat Akhir: {res['galat']}")

        # --- BAGIAN TABEL & UNDUH (MIRIP SECANT) ---
        with st.container(border=True):
            st.header("📈 :: Tabel Iterasi & Ekspor Data")

            # Buat DataFrame
            df = pd.DataFrame(data)
            st.dataframe(df, use_container_width=True)
            st.caption("Gunakan scroll untuk melihat semua data presisi penuh.")

            # Siapkan Data Unduhan
            csv_data = df.to_csv(index=False).encode('utf-8')
            output = io.BytesIO()
            with pd.ExcelWriter(output, engine='xlsxwriter') as writer:
                df.to_excel(writer, index=False, sheet_name='Iterasi Newton-Raphson')
            excel_data = output.getvalue()

            # Tombol Unduh
            col_unduh1, col_unduh2 = st.columns(2)
            col_unduh1.download_button(label="📥 Unduh sebagai CSV", data=csv_data, file_name="hasil_newton_raphson.csv", mime="text/csv", use_container_width=True)
            col_unduh2.download_button(label="📥 Unduh sebagai Excel", data=excel_data, file_name="hasil_newton_raphson.xlsx", mime="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", use_container_width=True)

        # --- Rincian Steps ---
        st.markdown("---")
        st.header("🔬 :: Bedah Pengerjaan (Per Suku)")

        for step in res['steps']:
            i = step['iterasi']
            judul = f"✅ Iterasi {i} (SELESAI)" if step['is_done'] else f"➡️ Iterasi {i} | Akar Baru ≈ {step['b']}"

            with st.expander(judul, expanded=step['is_done']):
                st.info(f"**Data Awal:** a = {step['a']}")

                # KOLOM PENGERJAAN DETIL f(a) dan f'(a)
                col1, col2 = st.columns(2)
                with col1:
                    st.markdown("#### 1. Hitung f(a)")
                    st.code(step['detail_fa'], language="text")
                with col2:
                    st.markdown("#### 2. Hitung f'(a)")
                    st.code(step['detail_fpa'], language="text")

                st.divider()

                # LANGKAH 4
                st.markdown("#### Langkah 3: Hitung b (Rumus Newton)")
                st.latex(r"b = a - \frac{f(a)}{f'(a)}")
                st.code("\n".join(step['calc_b']), language="text")

                st.divider()

                # LANGKAH 5 (Detil f(b) dan f'(b))
                col3, col4 = st.columns(2)
                with col3:
                    st.markdown("#### Langkah 4: Hitung f(b) untuk cek galat")
                    st.code(step['detail_fb'], language="text")
                with col4:
                    st.markdown("#### Hitung f'(b) (Persiapan iterasi selanjutnya)")
                    st.code(step['detail_fpb'], language="text")

                st.divider()

                # LANGKAH 6 & 7
                st.markdown("#### Langkah 5: Cek Error")
                st.code(f"|f(b)| = {step['galat']} < {tol_in} ?", language="text")

                if step['is_done']:
                    st.success("Selesai. Toleransi terpenuhi.")
                else:
                    st.warning("Belum memenuhi toleransi.")
                    st.info(f"Update a baru = {step['b']}")