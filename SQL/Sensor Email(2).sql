SELECT
    EMAIL,
    LOWER(SUBSTR(email, 1, 1)) ||
    RPAD('*', instr(email, '@')-3, '*') ||
    LOWER(SUBSTR(email, instr(email, '@')-1)) "Sensor Email"
FROM
    D_CLIENTS;