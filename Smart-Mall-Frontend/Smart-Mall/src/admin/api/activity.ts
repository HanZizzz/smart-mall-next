import adminRequest from "@/admin/utils/request";

export function listActivitiesAdmin() {
  return adminRequest.get("/activity/admin/list");
}

export function createActivity(data: Record<string, unknown>) {
  return adminRequest.post("/activity/admin", data);
}
