def knapsack(weights, values, W):
    n = len(weights)
    dp = [[0] * (W + 1) for _ in range(n + 1)]

    # Mengisi tabel DP
    for i in range(1, n + 1):
        weight = weights[i-1]
        value = values[i-1]
        for w in range(1, W + 1):
            if weight <= w:
                dp[i][w] = max(dp[i-1][w], dp[i-1][w - weight] + value)
            else:
                dp[i][w] = dp[i-1][w]

    # Menentukan barang yang diambil
    selected_items = []
    w = W
    for i in range(n, 0, -1):
        # Jika nilai berubah, berarti barang ini diambil
        if dp[i][w] != dp[i-1][w]:
            item_index = i - 1
            selected_items.append({
                "bobot": weights[item_index],
                "nilai": values[item_index]
            })
            w -= weights[item_index]

    selected_items.reverse()
    return dp[n][W], selected_items

# --- Data Contoh ---
weights = [2, 3, 4, 5]
values = [3, 4, 5, 6]
W = 5

# --- Eksekusi dan Cetak Hasil ---
max_value, items = knapsack(weights, values, W)

print(f"✅ Nilai Maksimal: {max_value}")
print("📦 Barang yang Dimasukkan:")
for item in items:
    print(f"  - Bobot: {item['bobot']}, Nilai: {item['nilai']}")