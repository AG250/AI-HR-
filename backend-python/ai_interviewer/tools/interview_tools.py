
from typing import Dict
import os

# 注意：这个函数需要 `reportlab` 库。 pip install reportlab
# 我们将在 `requirements.txt` 中包含它。

def generate_pdf_report(summary_data: Dict, interview_id: str) -> str:
    """
    根据面试总结数据生成一个简单的PDF报告。
    这是一个骨架实现，实际应用中可以做得更精美。

    Args:
        summary_data (Dict): 来自 SummaryAgent 的总结数据。
        interview_id (str): 面试ID，用于命名文件。

    Returns:
        str: 生成的PDF文件的绝对路径。
    """
    try:
        from reportlab.pdfgen import canvas
        from reportlab.lib.pagesizes import letter
        from reportlab.pdfbase import pdfmetrics
        from reportlab.pdfbase.ttfonts import TTFont
    except ImportError:
        print("--- [Tool] PDF generation skipped: `reportlab` is not installed. ---")
        return f"/path/to/reports/{interview_id}_report.pdf" # 返回一个模拟路径

    # 确保报告目录存在
    reports_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..', 'reports'))
    if not os.path.exists(reports_dir):
        os.makedirs(reports_dir)

    file_path = os.path.join(reports_dir, f"{interview_id}_report.pdf")

    # 注册中文字体 (请确保你有这个字体文件，或者换成系统有的中文字体)
    # 这里我们假设在项目根目录下有一个 `fonts` 文件夹
    font_path = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..', 'fonts', 'SimSun.ttf'))
    if os.path.exists(font_path):
        pdfmetrics.registerFont(TTFont('SimSun', font_path))
        font_name = 'SimSun'
    else:
        print(f"--- [Tool] Warning: Font file not found at {font_path}. PDF text might not render correctly. ---")
        font_name = 'Helvetica' # Fallback

    c = canvas.Canvas(file_path, pagesize=letter)
    width, height = letter

    c.setFont(font_name, 24)
    c.drawCentredString(width / 2.0, height - 50, "AI 面试评估报告")

    c.setFont(font_name, 12)
    text_y = height - 100

    def draw_text(label, content, y_start):
        c.drawString(72, y_start, f"{label}:")
        if isinstance(content, list):
            for i, item in enumerate(content):
                c.drawString(90, y_start - (i + 1) * 20, f"- {item}")
            return y_start - (len(content) + 1) * 20
        else:
            c.drawString(90, y_start - 20, str(content))
            return y_start - 40

    text_y = draw_text("总体表现", summary_data.get("overall_performance", "N/A"), text_y)
    text_y = draw_text("主要优点", summary_data.get("strengths", []), text_y)
    text_y = draw_text("待改进领域", summary_data.get("areas_for_improvement", []), text_y)
    text_y = draw_text("录用建议", summary_data.get("recommendation", "N/A"), text_y)

    c.save()
    print(f"--- [Tool] PDF report generated at: {file_path} ---")
    return file_path
