import json
import os
import urllib.request
import urllib.error

BASE = os.getenv("API_BASE", "http://127.0.0.1:18080/api")
OPENER = urllib.request.build_opener(urllib.request.ProxyHandler({}))


def request(method, path, data=None, token=None):
    url = BASE + path
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    body = None if data is None else json.dumps(data).encode("utf-8")
    req = urllib.request.Request(url, data=body, headers=headers, method=method)
    try:
        with OPENER.open(req, timeout=20) as resp:
            text = resp.read().decode("utf-8", errors="replace")
            return resp.status, json.loads(text)
    except urllib.error.HTTPError as e:
        text = e.read().decode("utf-8", errors="replace")
        try:
            payload = json.loads(text)
        except Exception:
            payload = {"raw": text}
        return e.code, payload


results = {}

status, admin_login = request("POST", "/auth/login", {"username": "admin", "password": "Admin123"})
results["admin_login"] = {"http": status, "body": admin_login}
admin_token = (admin_login.get("data") or {}).get("token")

status, user_login = request("POST", "/auth/login", {"username": "demo_u01", "password": "Admin123"})
results["user_login"] = {"http": status, "body": user_login}
user_token = (user_login.get("data") or {}).get("token")

status, pending_login = request("POST", "/auth/login", {"username": "demo_u04", "password": "Admin123"})
results["pending_user_login"] = {"http": status, "body": pending_login}
pending_token = (pending_login.get("data") or {}).get("token")

status, unauth_admin = request("GET", "/admin/users?page=1&size=2")
results["unauth_admin_users"] = {"http": status, "body": unauth_admin}

status, admin_users = request("GET", "/admin/users?page=1&size=5", token=admin_token)
results["admin_users"] = {
    "http": status,
    "records": len((admin_users.get("data") or {}).get("records") or []),
    "total": (admin_users.get("data") or {}).get("total")
}

status, admin_verifications = request("GET", "/admin/users/verifications?page=1&size=5&verified=0", token=admin_token)
ver_records = (admin_verifications.get("data") or {}).get("records") or []
results["admin_verifications"] = {
    "http": status,
    "records": len(ver_records),
    "sample_usernames": [u.get("username") for u in ver_records[:5]]
}

status, admin_reports = request("GET", "/admin/reports?page=1&size=5", token=admin_token)
report_records = (admin_reports.get("data") or {}).get("records") or []
results["admin_reports"] = {
    "http": status,
    "records": len(report_records),
    "sample_statuses": [r.get("status") for r in report_records[:5]]
}

status, forbidden_admin = request("GET", "/admin/users?page=1&size=2", token=user_token)
results["user_access_admin"] = {"http": status, "body": forbidden_admin}

status, user_orders = request("GET", "/chat/orders?page=1&size=20", token=user_token)
orders = (user_orders.get("data") or {}).get("records") or []
reportable = next((o for o in orders if o.get("status") in ("CONFIRMED", "COMPLETED")), None)
results["user_orders"] = {
    "http": status,
    "records": len(orders),
    "reportable_order": {
        "id": reportable.get("id"),
        "orderNo": reportable.get("orderNo"),
        "status": reportable.get("status")
    } if reportable else None
}

created_report_id = None
if reportable:
    status, create_report = request("POST", "/reports", {
        "orderId": reportable["id"],
        "reason": "交易纠纷",
        "description": "联调验证：用户端提交投诉"
    }, token=user_token)
    results["create_report"] = {"http": status, "body": create_report}
    created_report_id = (create_report.get("data") or {}).get("id")
else:
    results["create_report"] = {"http": None, "body": "no_reportable_order"}

status, submit_ver = request("POST", "/auth/verification", {
    "studentId": "TEST20260415001",
    "school": "联调测试学校"
}, token=pending_token)
results["submit_verification"] = {"http": status, "body": submit_ver}

status, search_pending = request("GET", "/admin/users?page=1&size=2&keyword=demo_u04", token=admin_token)
pending_records = (search_pending.get("data") or {}).get("records") or []
pending_user = pending_records[0] if pending_records else {}
pending_user_id = pending_user.get("id")
results["admin_search_demo_u04"] = {
    "http": status,
    "user": {
        "id": pending_user_id,
        "username": pending_user.get("username"),
        "verified": pending_user.get("verified"),
        "studentId": pending_user.get("studentId"),
        "school": pending_user.get("school")
    }
}

if pending_user_id:
    status, approve_ver = request("PUT", f"/admin/users/{pending_user_id}/verification?verified=1", token=admin_token)
    results["approve_verification"] = {"http": status, "body": approve_ver}
    status, user_me_after_ver = request("GET", "/auth/me", token=pending_token)
    results["pending_user_me_after_approve"] = {
        "http": status,
        "verified": (user_me_after_ver.get("data") or {}).get("verified"),
        "school": (user_me_after_ver.get("data") or {}).get("school")
    }

status, search_reset = request("GET", "/admin/users?page=1&size=2&keyword=demo_u04", token=admin_token)
reset_records = (search_reset.get("data") or {}).get("records") or []
reset_user_id = reset_records[0].get("id") if reset_records else None

if reset_user_id:
    status, reset_pw = request("PUT", f"/admin/users/{reset_user_id}/password-reset", {"newPassword": "Temp12345"}, token=admin_token)
    results["reset_password_temp"] = {
        "http": status,
        "body": {"code": reset_pw.get("code"), "message": reset_pw.get("message")}
    }
    status, login_temp = request("POST", "/auth/login", {"username": "demo_u04", "password": "Temp12345"})
    results["login_with_temp_password"] = {
        "http": status,
        "body": {"code": login_temp.get("code"), "message": login_temp.get("message")}
    }
    status, reset_back = request("PUT", f"/admin/users/{reset_user_id}/password-reset", {"newPassword": "Admin123"}, token=admin_token)
    results["reset_password_back"] = {
        "http": status,
        "body": {"code": reset_back.get("code"), "message": reset_back.get("message")}
    }

status, search_toggle = request("GET", "/admin/users?page=1&size=2&keyword=demo_u05", token=admin_token)
toggle_records = (search_toggle.get("data") or {}).get("records") or []
toggle_user_id = toggle_records[0].get("id") if toggle_records else None
if toggle_user_id:
    status, disable_user = request("PUT", f"/admin/users/{toggle_user_id}/status?status=0", token=admin_token)
    results["disable_user"] = {
        "http": status,
        "body": {
            "code": disable_user.get("code"),
            "message": disable_user.get("message"),
            "status": (disable_user.get("data") or {}).get("status")
        }
    }
    status, disabled_login = request("POST", "/auth/login", {"username": "demo_u05", "password": "Admin123"})
    results["disabled_user_login"] = {"http": status, "body": disabled_login}
    status, enable_user = request("PUT", f"/admin/users/{toggle_user_id}/status?status=1", token=admin_token)
    results["enable_user"] = {
        "http": status,
        "body": {
            "code": enable_user.get("code"),
            "message": enable_user.get("message"),
            "status": (enable_user.get("data") or {}).get("status")
        }
    }

if created_report_id:
    status, handle_created = request("PUT", f"/admin/reports/{created_report_id}/handle", {
        "status": "PROCESSING",
        "handleResult": "联调验证：管理员已接单处理",
        "creditDelta": -5,
        "reportedUserStatus": 1
    }, token=admin_token)
    body = handle_created if isinstance(handle_created, dict) else {}
    results["handle_report"] = {
        "http": status,
        "body": {
            "code": body.get("code"),
            "message": body.get("message"),
            "status": (body.get("data") or {}).get("status"),
            "handler": ((body.get("data") or {}).get("handler") or {}).get("username"),
            "handleResult": (body.get("data") or {}).get("handleResult")
        }
    }

print(json.dumps(results, ensure_ascii=False, indent=2))
