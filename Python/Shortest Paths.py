import heapq

def dijkstra(graph, start):
    # Menyimpan jarak terpendek dari start ke setiap node
    shortest_paths = {node: float('inf') for node in graph}
    shortest_paths[start] = 0

    # Priority queue untuk memilih node dengan jarak terpendek
    # Berisi tuple (jarak, node)
    priority_queue = [(0, start)]

    while priority_queue:
        current_distance, current_node = heapq.heappop(priority_queue)

        # Jika jarak yang diambil lebih besar dari yang sudah tersimpan, abaikan
        if current_distance > shortest_paths[current_node]:
            continue

        # Perbarui jarak ke tetangga node
        for neighbor, weight in graph[current_node]:
            distance = current_distance + weight

            # Jika ditemukan jalur yang lebih pendek
            if distance < shortest_paths[neighbor]:
                shortest_paths[neighbor] = distance
                heapq.heappush(priority_queue, (distance, neighbor))

    return shortest_paths

# Representasi graf sebagai adjacency list
graph = {
    'A': [('B', 1), ('C', 4)],
    'B': [('A', 1), ('C', 2), ('D', 5)],
    'C': [('A', 4), ('B', 2), ('D', 1)],
    'D': [('B', 5), ('C', 1)]
}

# Penggunaan
start_node = 'A'
shortest_paths_result = dijkstra(graph, start_node)
print(f"Shortest paths from {start_node}:")
print(shortest_paths_result)

# Output yang diharapkan:
# Shortest paths from A:
# {'A': 0, 'B': 1, 'C': 3, 'D': 4}