def quick_sort(arr, depth=0):
    print(" " * depth + f'Memanggil quick_sort untuk: {arr}') # Analisis tahap rekursi

    if len(arr) <= 1:
        print(" " * depth + f'Kembalikan: {arr}') # Basis kasus
        return arr
    else:
        pivot = arr[len(arr) // 2]
        left = [x for x in arr if x < pivot]
        middle = [x for x in arr if x == pivot]
        right = [x for x in arr if x > pivot]

        # Menampilkan proses pembagian
        print(" " * depth + f'Pivot: {pivot}')
        print(" " * depth + f'Kiri: {left}, Tengah: {middle}, Kanan: {right}')

        sorted_left = quick_sort(left, depth + 1)
        sorted_right = quick_sort(right, depth + 1)

        hasil = sorted_left + middle + sorted_right
        print(" " * depth + f'Hasil penggabungan: {hasil}') # Hasil tiap tahap
        return hasil

# Contoh penggunaan
prices = [105000, 89000, 120000, 75000, 95000]
sorted_prices = quick_sort(prices)
print("Harga produk terurut:", sorted_prices)