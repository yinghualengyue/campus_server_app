package com.xiaoban.campus
import org.json.JSONObject
import org.json.JSONArray

fun helpFulfilmentPreview(route:String):JSONObject {
 val item=JSONObject().put("id",7001).put("title","图书馆资料交接 · 界面验证示例").put("status","ASSIGNED").put("version",3).put("publisherId",11).put("assigneeId",22).put("rewardPoints",20).put("applyDeadline","2026-11-03 09:00").put("completeDue","2026-11-03 17:00").put("returnDue","2026-11-04 17:00").put("agreement","完成交接后请双方核对，归还资料单独约定。")
 val result=JSONObject().put("item",item).put("cases",JSONArray()).put("receipts",JSONArray()).put("evidence",JSONArray()).put("appeals",JSONArray())
 if(route=="help-receipt") result.put("receipts",JSONArray().put(JSONObject().put("id",1).put("version",2).put("body","已将资料放在约定交接点，这是用于布局检查的虚构说明。").put("createdAt","2026-11-02 12:00").put("imagesJson","[]")))
 else {
  val cancel=route=="help-cancel"
  result.put("cases",JSONArray().put(JSONObject().put("id",7).put("type",if(cancel)"CANCEL" else "DISPUTE").put("status","OPEN").put("version",1).put("source","STUDENT").put("initiatorId",11).put("reason","实际安排变化，希望协商取消，等待另一方明确答复。").put("expiresAt","2026-11-03 12:00").put("createdAt","2026-11-02 12:00")))
  if(!cancel) {
   result.put("stage",JSONObject().put("stage","ACCEPTED").put("ownerId",99).put("evidenceVersion",1).put("deadline","2026-11-04 12:00"))
   result.put("evidence",JSONArray().put(JSONObject().put("authorId",11).put("version",1).put("body","双方请按实际事实补充说明，图片只在授权范围内读取。").put("createdAt","2026-11-02 13:00").put("imagesJson","[]")))
  }
 }
 return result
}
