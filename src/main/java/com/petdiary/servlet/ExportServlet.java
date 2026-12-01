package com.petdiary.servlet;

import com.petdiary.entity.CareDiary;
import com.petdiary.entity.Handbook;
import com.petdiary.entity.InnerDiary;
import com.petdiary.entity.OwnerJournal;
import com.petdiary.entity.Pet;
import com.petdiary.entity.User;
import com.petdiary.exception.BizException;
import com.petdiary.service.CareDiaryService;
import com.petdiary.service.HandbookService;
import com.petdiary.service.InnerDiaryService;
import com.petdiary.service.JournalService;
import com.petdiary.service.PetService;
import com.petdiary.util.StatusUtil;
import com.petdiary.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 原生 Servlet：把一只宠物的养成摘要与三类日记导出为单个 HTML 文件。
 */
public class ExportServlet extends HttpServlet {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = WebUtil.currentUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String idParam = request.getParameter("petId");
        long petId;
        try {
            petId = Long.parseLong(idParam);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "宠物编号不合法");
            return;
        }

        WebApplicationContext context =
                WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
        PetService petService = context.getBean(PetService.class);
        CareDiaryService careDiaryService = context.getBean(CareDiaryService.class);
        InnerDiaryService innerDiaryService = context.getBean(InnerDiaryService.class);
        JournalService journalService = context.getBean(JournalService.class);
        HandbookService handbookService = context.getBean(HandbookService.class);

        try {
            Pet pet = petService.get(petId);
            if (!pet.getOwnerId().equals(user.getId())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "只能导出自己的宠物记录");
                return;
            }
            List<CareDiary> careDiaries = careDiaryService.pageByPet(petId, 1, 1000).getList();
            List<InnerDiary> innerDiaries = innerDiaryService.pageByPet(petId, 1, 1000).getList();
            List<OwnerJournal> journals = journalService.mineByPet(user.getId(), petId);
            Map<String, List<Handbook>> handbook = handbookService.grouped(user.getId());

            String html = buildHtml(pet, careDiaries, innerDiaries, journals, handbook);

            response.setCharacterEncoding("UTF-8");
            response.setContentType("text/html;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"pet-" + petId + ".html\"");
            try (PrintWriter writer = response.getWriter()) {
                writer.write(html);
            }
        } catch (BizException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    private String buildHtml(Pet pet, List<CareDiary> careDiaries, List<InnerDiary> innerDiaries,
                             List<OwnerJournal> journals, Map<String, List<Handbook>> handbook) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"UTF-8\">")
                .append("<title>").append(esc(pet.getNickname())).append(" 的养成记录</title>")
                .append("<style>")
                .append("body{font-family:-apple-system,'Microsoft YaHei',sans-serif;max-width:860px;margin:40px auto;padding:0 20px;color:#2f3542;line-height:1.7;background:#f7f9fc}")
                .append("h1{font-size:26px;margin-bottom:4px}h2{font-size:19px;margin-top:36px;border-left:5px solid #6c8cff;padding-left:10px}")
                .append(".meta{color:#7b8794;font-size:14px}")
                .append(".card{background:#fff;border-radius:12px;padding:18px 22px;margin-top:14px;box-shadow:0 2px 10px rgba(47,53,66,.06)}")
                .append(".attrs span{display:inline-block;margin-right:22px;font-weight:600}")
                .append(".item{border-bottom:1px dashed #e3e8f0;padding:10px 0}.item:last-child{border-bottom:none}")
                .append(".time{color:#9aa5b1;font-size:13px}.tag{display:inline-block;background:#eef2ff;color:#4c6ef5;border-radius:6px;padding:1px 8px;font-size:12px;margin-right:8px}")
                .append("</style></head><body>");

        sb.append("<h1>").append(esc(pet.getNickname())).append(" 的养成记录</h1>");
        sb.append("<div class=\"meta\">种类：").append(esc(pet.getSpeciesName()))
                .append("　主人：").append(esc(pet.getOwnerName()))
                .append("　导出时间：").append(java.time.LocalDateTime.now().format(TIME_FORMAT))
                .append("</div>");

        sb.append("<div class=\"card\"><h2 style=\"margin-top:0\">养成摘要</h2><div class=\"attrs\">")
                .append("<span>饥饿值：").append(pet.getHunger()).append("</span>")
                .append("<span>心情值：").append(pet.getMood()).append("</span>")
                .append("<span>健康值：").append(pet.getHealth()).append("</span>")
                .append("<span>当前状态：").append(StatusUtil.text(pet.getStatus())).append("</span>")
                .append("</div></div>");

        sb.append("<h2>培养日记</h2><div class=\"card\">");
        appendCareDiaries(sb, careDiaries);
        sb.append("</div>");

        sb.append("<h2>宠物内心日记</h2><div class=\"card\">");
        appendInnerDiaries(sb, innerDiaries);
        sb.append("</div>");

        sb.append("<h2>主人心得</h2><div class=\"card\">");
        appendJournals(sb, journals);
        sb.append("</div>");

        sb.append("<h2>图鉴</h2><div class=\"card\">");
        appendHandbook(sb, handbook);
        sb.append("</div></body></html>");
        return sb.toString();
    }

    private void appendCareDiaries(StringBuilder sb, List<CareDiary> list) {
        if (list.isEmpty()) {
            sb.append("<p class=\"meta\">暂无培养日记</p>");
            return;
        }
        for (CareDiary d : list) {
            sb.append("<div class=\"item\"><span class=\"tag\">").append(esc(StatusUtil.actionText(d.getActionType())))
                    .append("</span>").append(esc(d.getChangeSummary()))
                    .append("<div class=\"time\">").append(d.getCreateTime() == null ? "" : d.getCreateTime().format(TIME_FORMAT));
            if (d.getRemark() != null && !d.getRemark().isBlank()) {
                sb.append("　备注：").append(esc(d.getRemark()));
            }
            sb.append("</div></div>");
        }
    }

    private void appendInnerDiaries(StringBuilder sb, List<InnerDiary> list) {
        if (list.isEmpty()) {
            sb.append("<p class=\"meta\">暂无内心日记</p>");
            return;
        }
        for (InnerDiary d : list) {
            sb.append("<div class=\"item\">").append(esc(d.getContent()))
                    .append("<div class=\"time\">").append(d.getCreateTime() == null ? "" : d.getCreateTime().format(TIME_FORMAT))
                    .append("</div></div>");
        }
    }

    private void appendJournals(StringBuilder sb, List<OwnerJournal> list) {
        if (list.isEmpty()) {
            sb.append("<p class=\"meta\">暂无主人心得</p>");
            return;
        }
        for (OwnerJournal j : list) {
            sb.append("<div class=\"item\"><strong>").append(esc(j.getTitle())).append("</strong>")
                    .append("<div>").append(esc(j.getContent()).replace("\n", "<br>")).append("</div>")
                    .append("<div class=\"time\">").append(j.getUpdateTime() == null ? "" : j.getUpdateTime().format(TIME_FORMAT))
                    .append("　").append(esc(StatusUtil.auditText(j.getAuditStatus()))).append("</div></div>");
        }
    }

    private void appendHandbook(StringBuilder sb, Map<String, List<Handbook>> handbook) {
        appendHandbookBlock(sb, "已领养种类", handbook.get("SPECIES"));
        appendHandbookBlock(sb, "使用过的道具", handbook.get("ITEM"));
        appendHandbookBlock(sb, "经历过的状态", handbook.get("STATUS"));
    }

    private void appendHandbookBlock(StringBuilder sb, String title, List<Handbook> list) {
        sb.append("<div class=\"item\"><strong>").append(title).append("：</strong>");
        if (list == null || list.isEmpty()) {
            sb.append("<span class=\"meta\">暂无</span>");
        } else {
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) {
                    sb.append("、");
                }
                sb.append(esc(list.get(i).getDisplayName()));
            }
        }
        sb.append("</div>");
    }

    private String esc(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
