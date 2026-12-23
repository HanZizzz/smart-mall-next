# JWT RSA Keys Directory

Do not commit `private.pem` or `public.pem` to version control.

Generate a local 2048-bit RSA key pair (PKCS#8) before starting the backend:

```bash
openssl genpkey -algorithm RSA -out private.pem -pkeyopt rsa_keygen_bits:2048
openssl rsa -in private.pem -pubout -out public.pem
```
