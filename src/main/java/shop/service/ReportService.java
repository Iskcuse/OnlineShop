package shop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import shop.dao.ReportDao;
import shop.model.report.CategoryRevenue;
import shop.model.report.CustomerStats;
import shop.model.report.StatusStats;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {
    private final ReportDao reportDao;

    public ReportService(ReportDao reportDao) {
        this.reportDao = reportDao;
    }

    public List<CategoryRevenue> revenueByCategory() {
        return reportDao.revenueByCategory();
    }

    public List<CustomerStats> topCustomers(BigDecimal minTotal) {
        if (minTotal == null || minTotal.signum() < 0) {
            throw new IllegalArgumentException("Порог суммы не может быть отрицательным");
        }
        return reportDao.topCustomers(minTotal);
    }

    public List<StatusStats> ordersByStatus() {
        return reportDao.ordersByStatus();
    }
}
