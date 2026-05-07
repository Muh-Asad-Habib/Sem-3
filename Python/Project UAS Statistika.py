import math

data_soal = [
    [16, 20, 8],
    [21, 25, 10],
    [26, 30, 7],
    [31, 35, 27],
    [36, 40, 9],
    [41, 45, 14],
    [46, 50, 32]
]

n = 0
sum_fx = 0
list_x = []

for baris in data_soal:
    bawah, atas, f = baris
    x = (bawah + atas) / 2
    n += f
    sum_fx += (f * x)
    list_x.append(x)

mean = sum_fx / n

print("\n" + "="*85)
print("1. TABEL DEVIASI RATA-RATA")
print("="*85)
header_1 = f"| {'Kl':^3} | {'Interval':^12} | {'f':^4} | {'x (Tengah)':^12} | {'f.x':^8} | {'|x - X|':^10} | {'f.|x - X|':^11} |"
print("-" * len(header_1))
print(header_1)
print("-" * len(header_1))

sum_f_abs_dev = 0

for i, baris in enumerate(data_soal):
    bawah, atas, f = baris
    x = list_x[i]
    fx = f * x

    abs_dev = abs(x - mean)
    f_abs_dev = f * abs_dev
    sum_f_abs_dev += f_abs_dev

    print(f"| {i+1:^3} | {bawah}-{atas:<9} | {f:^4} | {x:^12} | {fx:^8.0f} | {abs_dev:^10.2f} | {f_abs_dev:^11.2f} |")

print("-" * len(header_1))
print(f"| {'TOTAL':<18} | {n:^4} | {'-':^12} | {sum_fx:^8.0f} | {'-':^10} | {sum_f_abs_dev:^11.2f} |")
print("-" * len(header_1))

md = sum_f_abs_dev / n
print(f"\n[HASIL DEVIASI RATA-RATA]")
print(f"Nilai rata-rata (X) = {sum_fx:.0f} / {n} = {mean:.3f}")
print(f"MD = (Σf.|x - X|) / n")
print(f"MD = {sum_f_abs_dev:.2f} / {n}")
print(f"MD = {md:.4f}")


print("\n\n" + "="*105)
print("2. TABEL SIMPANGAN BAKU")
print("="*105)

header_2 = f"| {'Kelas':^10} | {'Freq (f)':^8} | {'Xi (Tengah)':^11} | {'f.Xi':^8} | {'Xi - X':^10} | {'(Xi - X)^2':^12} | {'f(Xi - X)^2':^13} |"
print("-" * len(header_2))
print(header_2)
print("-" * len(header_2))

sum_f_sq_dev = 0

for i, baris in enumerate(data_soal):
    bawah, atas, f = baris
    x = list_x[i]
    fx = f * x

    dev = x - mean
    sq_dev = dev ** 2
    f_sq_dev = f * sq_dev

    sum_f_sq_dev += f_sq_dev

    interval_str = f"{bawah}-{atas}"
    print(f"| {interval_str:^10} | {f:^8} | {x:^11} | {fx:^8.0f} | {dev:^10.2f} | {sq_dev:^12.2f} | {f_sq_dev:^13.2f} |")

print("-" * len(header_2))
print(f"| {'TOTAL':<10} | {n:^8} | {'-':^11} | {sum_fx:^8.0f} | {'-':^10} | {'-':^12} | {sum_f_sq_dev:^13.2f} |")
print("-" * len(header_2))

s = math.sqrt(sum_f_sq_dev / (n - 1))

print(f"\n[HASIL SIMPANGAN BAKU]")
print(f"Nilai rata-rata (X) = {sum_fx:.0f} / {n} = {mean:.3f}")
print(f"Rumus S = sqrt( Σf(Xi - X)^2 / (n-1) )")
print(f"S = sqrt( {sum_f_sq_dev:.2f} / {n - 1} )")
print(f"S = sqrt( {sum_f_sq_dev / (n - 1):.2f} )")
print(f"S = {s:.3f}")