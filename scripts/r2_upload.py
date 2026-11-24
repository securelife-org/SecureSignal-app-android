#!/usr/bin/env python3
"""Zero-dependency Cloudflare R2 S3-compatible SigV4 uploader (streams file in 1 MB chunks)."""
import datetime
import hashlib
import hmac
import http.client
import os
import sys
import urllib.parse


def sign(key: bytes, msg: str) -> bytes:
    return hmac.new(key, msg.encode("utf-8"), hashlib.sha256).digest()


def main() -> None:
    if len(sys.argv) < 3:
        sys.exit("Usage: r2_upload.py <local_file> <object_key> [content_type]")

    local_file = sys.argv[1]
    object_key = sys.argv[2].lstrip("/")
    content_type = sys.argv[3] if len(sys.argv) > 3 else "application/octet-stream"

    account_id = os.environ["R2_ACCOUNT_ID"]
    bucket = os.environ["R2_BUCKET"]
    access_key = os.environ["R2_ACCESS_KEY_ID"]
    secret_key = os.environ["R2_SECRET_ACCESS_KEY"]

    # Compute SHA-256 & file size
    h = hashlib.sha256()
    size = 0
    with open(local_file, "rb") as f:
        while True:
            chunk = f.read(1024 * 1024)
            if not chunk:
                break
            h.update(chunk)
            size += len(chunk)
    payload_hash = h.hexdigest()

    host = f"{account_id}.r2.cloudflarestorage.com"
    canonical_uri = f"/{urllib.parse.quote(bucket, safe='')}/{urllib.parse.quote(object_key, safe='/')}"
    region = "auto"
    service = "s3"

    now = datetime.datetime.now(datetime.timezone.utc)
    amz_date = now.strftime("%Y%m%dT%H%M%SZ")
    date_stamp = now.strftime("%Y%m%d")

    headers_to_sign = {
        "cache-control": "no-cache",
        "content-type": content_type,
        "host": host,
        "x-amz-content-sha256": payload_hash,
        "x-amz-date": amz_date,
    }
    signed_headers = ";".join(sorted(headers_to_sign.keys()))
    canonical_headers = "".join(f"{k}:{headers_to_sign[k]}\n" for k in sorted(headers_to_sign.keys()))
    canonical_request = f"PUT\n{canonical_uri}\n\n{canonical_headers}\n{signed_headers}\n{payload_hash}"

    credential_scope = f"{date_stamp}/{region}/{service}/aws4_request"
    string_to_sign = (
        f"AWS4-HMAC-SHA256\n{amz_date}\n{credential_scope}\n"
        f"{hashlib.sha256(canonical_request.encode('utf-8')).hexdigest()}"
    )

    k_date = sign(("AWS4" + secret_key).encode("utf-8"), date_stamp)
    k_region = sign(k_date, region)
    k_service = sign(k_region, service)
    k_signing = sign(k_service, "aws4_request")
    signature = hmac.new(k_signing, string_to_sign.encode("utf-8"), hashlib.sha256).hexdigest()

    auth_header = (
        f"AWS4-HMAC-SHA256 Credential={access_key}/{credential_scope}, "
        f"SignedHeaders={signed_headers}, Signature={signature}"
    )

    conn = http.client.HTTPSConnection(host, timeout=300)
    conn.putrequest("PUT", canonical_uri)
    conn.putheader("Host", host)
    conn.putheader("Content-Type", content_type)
    conn.putheader("Cache-Control", "no-cache")
    conn.putheader("Content-Length", str(size))
    conn.putheader("x-amz-content-sha256", payload_hash)
    conn.putheader("x-amz-date", amz_date)
    conn.putheader("Authorization", auth_header)
    conn.endheaders()

    with open(local_file, "rb") as f:
        while True:
            chunk = f.read(1024 * 1024)
            if not chunk:
                break
            conn.send(chunk)

    resp = conn.getresponse()
    body = resp.read().decode("utf-8", errors="replace")
    if resp.status not in (200, 201, 204):
        sys.exit(f"R2 upload failed: HTTP {resp.status} {resp.reason}\n{body}")
    print(f"[r2] Uploaded {object_key} ({size} bytes, sha256={payload_hash}) -> HTTP {resp.status}")


if __name__ == "__main__":
    main()
