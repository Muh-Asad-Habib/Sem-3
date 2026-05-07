def fibonacci_sequence(n):
    if n < 0:
        raise ValueError("n must be non\-negative")
    dp = [0] * (n + 1)
    if n >= 1:
        dp[1] = 1
    for i in range(2, n + 1):
        dp[i] = dp[i - 1] + dp[i - 2]
    return dp

# Example usage
n =200000
seq = fibonacci_sequence(n)

print(f"Fibonacci sequence from index 0 to {n}:")
for i, val in enumerate(seq):
    print(f"Fibonacci ke {i} adalah: {val}")