CREATE DATABASE DATN_SD11
GO
USE DATN_SD11
GO
CREATE TABLE vai_tro(
id_vai_tro INT PRIMARY KEY IDENTITY(1,1),
ten_vai_tro NVARCHAR(255) NOT NULL,
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME,
mo_ta NVARCHAR(255)
)
GO
CREATE TABLE quyen_han(
id_quyen_han INT PRIMARY KEY IDENTITY(1,1),
ten_quyen_han NVARCHAR(255) NOT NULL,
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME
)
CREATE TABLE vai_tro_quyen_han(
id_vai_tro_quyen_han INT PRIMARY KEY IDENTITY(1,1),
id_quyen_han INT NOT NULL,
id_vai_tro INT NOT NULL,
FOREIGN KEY (id_vai_tro) REFERENCES vai_tro(id_vai_tro) ON DELETE CASCADE,
FOREIGN KEY (id_quyen_han) REFERENCES quyen_han(id_quyen_han) ON DELETE CASCADE
)
GO
CREATE TABLE nguoi_dung(
id_nguoi_dung INT PRIMARY KEY IDENTITY(1,1),
ma_nguoi_dung NVARCHAR(50) NOT NULL,
ten_dang_nhap NVARCHAR(50),
ho_ten NVARCHAR(255),
mat_khau VARCHAR(50),
email VARCHAR(50) NOT NULL,
so_dien_thoai VARCHAR(20),
gioi_tinh BIT,
ngay_sinh DATE,
avatar NVARCHAR(MAX),
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME,
id_vai_tro INT DEFAULT 4,
dia_chi NVARCHAR(255),
phan_loai NVARCHAR(50) DEFAULT N'THUONG',
trang_thai NVARCHAR(50) DEFAULT N'Hoạt động',
FOREIGN KEY (id_vai_tro) REFERENCES vai_tro(id_vai_tro) ON DELETE CASCADE
)
GO 
CREATE TABLE dia_chi_giao_hang (
    id_dia_chi_giao_hang INT PRIMARY KEY IDENTITY(1,1),
    id_nguoi_dung INT NOT NULL,
    dia_chi_chi_tiet NVARCHAR(255) NOT NULL,
    tinh_thanh NVARCHAR(255) NOT NULL,
    quan_huyen NVARCHAR(255) NOT NULL,
    ngay_tao DATETIME DEFAULT GETDATE(),
    ngay_update DATETIME,
    is_default BIT DEFAULT 0,
    FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung) ON DELETE CASCADE
)


GO
CREATE TABLE thuong_hieu(
id_thuong_hieu INT PRIMARY KEY IDENTITY(1,1),
ma_thuong_hieu VARCHAR(50) NOT NULL,
ten_thuong_hieu NVARCHAR(255) NOT NULL,
xuat_xu NVARCHAR(255) NOT NULL,
mo_ta NVARCHAR(255) NOT NULL,
logo NVARCHAR(MAX) NOT NULL,
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME
)
GO
CREATE TABLE danh_muc(
id_danh_muc INT PRIMARY KEY IDENTITY(1,1),
ma_danh_muc VARCHAR(50) NOT NULL,
ten_danh_muc NVARCHAR(255) NOT NULL,
trang_thai NVARCHAR(255) NOT NULL,
anh_danh_muc NVARCHAR(MAX),
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME
)
GO
CREATE TABLE bo_may(
id_bo_may INT PRIMARY KEY IDENTITY(1,1),
ma_bo_may VARCHAR(50) NOT NULL,
ten_bo_may NVARCHAR(255) NOT NULL,
xuat_xu_bo_may NVARCHAR(255) NOT NULL,
mo_ta_bo_may NVARCHAR(255) NOT NULL,
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME
)
GO
CREATE TABLE mau_sac(
id_mau_sac INT PRIMARY KEY IDENTITY(1,1),
ma_mau_sac VARCHAR(50) NOT NULL,
ten_mau_sac NVARCHAR(255) NOT NULL,
ma_mau NVARCHAR(50),
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME
)
GO
CREATE TABLE day_deo(
id_day_deo INT PRIMARY KEY IDENTITY(1,1),
ma_day_deo VARCHAR(50) NOT NULL,
ten_chat_lieu_day NVARCHAR(255) NOT NULL,
mau_sac_day NVARCHAR(255) NOT NULL,
kich_thuoc NVARCHAR(255) NOT NULL,
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME
)
GO
CREATE TABLE san_pham(
id_san_pham INT PRIMARY KEY IDENTITY(1,1),
id_thuong_hieu INT NOT NULL,
ma_san_pham VARCHAR(255) NOT NULL,
ten_san_pham NVARCHAR(255) NOT NULL,
ngay_san_xuat DATE NOT NULL,
tinh_nang NVARCHAR(255) NOT NULL,
bao_hanh NVARCHAR(255) NOT NULL,
be_day_mat_so NVARCHAR(255) NOT NULL,
chat_lieu_kinh NVARCHAR(255) NOT NULL,
hinh_dang NVARCHAR(255) NOT NULL,
chat_lieu_than_may NVARCHAR(255) NOT NULL,
duong_kinh_mat_so NVARCHAR(255) NOT NULL,
noi_san_xuat NVARCHAR(255) NOT NULL,
do_chong_nuoc VARCHAR(255) NOT NULL,
trang_thai NVARCHAR(255) NOT NULL DEFAULT 'Còn hàng',
anh_san_pham NVARCHAR(MAX),
id_danh_muc INT NOT NULL,
id_bo_may INT NOT NULL,
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME,
FOREIGN KEY (id_danh_muc) REFERENCES danh_muc(id_danh_muc) ON DELETE CASCADE,
FOREIGN KEY (id_bo_may) REFERENCES bo_may(id_bo_may) ON DELETE CASCADE,
FOREIGN KEY (id_thuong_hieu) REFERENCES thuong_hieu(id_thuong_hieu) ON DELETE CASCADE
)
GO
CREATE TABLE san_pham_chi_tiet(
id_san_pham_chi_tiet INT PRIMARY KEY IDENTITY(1,1),
ma_bien_the VARCHAR(255) NOT NULL,
gia_goc DECIMAL(18,2) NOT NULL,
gia_khuyen_mai DECIMAL(18,2) NOT NULL,
mo_ta_chi_tiet NVARCHAR(255) NOT NULL,
so_luong_ton_kho INT DEFAULT 0,
hinh_anh_mac_dinh NVARCHAR(MAX) NOT NULL,
trang_thai NVARCHAR(255) NOT NULL,
id_san_pham INT NOT NULL,
id_mau_sac INT NOT NULL,
id_day_deo INT NOT NULL,
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME,
FOREIGN KEY (id_san_pham) REFERENCES san_pham(id_san_pham) ON DELETE CASCADE,
FOREIGN KEY (id_mau_sac) REFERENCES mau_sac(id_mau_sac) ON DELETE CASCADE,
FOREIGN KEY (id_day_deo) REFERENCES day_deo(id_day_deo) ON DELETE CASCADE
)
GO
CREATE TABLE anh_dong_ho(
id_anh_dong_ho INT PRIMARY KEY IDENTITY(1,1),
duong_dan_url NVARCHAR(MAX) NOT NULL,
id_san_pham_chi_tiet INT NOT NULL,
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME,
FOREIGN KEY (id_san_pham_chi_tiet) REFERENCES san_pham_chi_tiet(id_san_pham_chi_tiet)  ON DELETE CASCADE
)
GO
CREATE TABLE khuyen_mai(
id_khuyen_mai INT PRIMARY KEY IDENTITY(1,1),
ma_khuyen_mai VARCHAR(255) NOT NULL,
ten_khuyen_mai NVARCHAR(255) NOT NULL,
gia_tri_khuyen_mai FLOAT NOT NULL,
ngay_bat_dau DATETIME NOT NULL,
ngay_ket_thuc DATETIME NOT NULL,
dieu_kien_ap_dung NVARCHAR(255) NOT NULL,
trang_thai NVARCHAR(255),
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME,
so_luong INT DEFAULT 1,
nguoi_su_dung NVARCHAR(255),
loai_khuyen_mai VARCHAR(50) DEFAULT N'PHAN_TRAM',
phan_loai_khach_hang NVARCHAR(50)
)
GO
CREATE TABLE khuyen_mai_nguoi_dung (
    id INT IDENTITY(1,1) PRIMARY KEY,
    id_khuyen_mai INT NOT NULL,
    id_nguoi_dung INT NOT NULL,
    CONSTRAINT FK_KMND_KhuyenMai FOREIGN KEY (id_khuyen_mai) REFERENCES khuyen_mai(id_khuyen_mai) ON DELETE CASCADE,
    CONSTRAINT FK_KMND_NguoiDung FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung) ON DELETE CASCADE
);
GO
-- Tạo bảng khach_le để lưu thông tin khách lẻ mua tại quầy
CREATE TABLE khach_le (
    id_khach_le BIGINT PRIMARY KEY IDENTITY(1,1),
    ho_ten NVARCHAR(255) NOT NULL,
    so_dien_thoai VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(255),
    dia_chi NVARCHAR(MAX),
    ngay_mua_gan_nhat DATETIME,
    tong_so_lan_mua INT DEFAULT 0,
    tong_tien_da_mua DECIMAL(18,2) DEFAULT 0.0,
    ngay_tao DATETIME DEFAULT GETDATE(),
    ngay_cap_nhat DATETIME DEFAULT GETDATE()
);
GO

-- Tạo index để tìm kiếm nhanh
CREATE INDEX idx_khach_le_so_dien_thoai ON khach_le(so_dien_thoai);
CREATE INDEX idx_khach_le_ho_ten ON khach_le(ho_ten);
CREATE INDEX idx_khach_le_ngay_mua_gan_nhat ON khach_le(ngay_mua_gan_nhat);
GO 
CREATE TABLE don_hang(
id_don_hang INT PRIMARY KEY IDENTITY(1,1),
ma_don_hang VARCHAR(255) NOT NULL,
id_khuyen_mai INT,
tong_tien_don_hang DECIMAL(18,2) NOT NULL,
tong_tien_thuc_te  DECIMAL(18,2) NOT NULL,
hinh_thuc_ban_hang NVARCHAR(255) NOT NULL,
phuong_thuc_thanh_toan NVARCHAR(255) NOT NULL,
trang_thai_don_hang NVARCHAR(255) NOT NULL,
id_nguoi_dung INT,
id_khach_le BIGINT,
ho_ten_nguoi_nhan NVARCHAR(255),
dia_chi_nhan_hang NVARCHAR(255),
van_chuyen NVARCHAR(255),
so_dien_thoai_nguoi_nhan VARCHAR(255) NOT NULL,
email_nguoi_nhan VARCHAR(255) NOT NULL,
trang_thai_thanh_toan INT DEFAULT 0,
ly_do_huy NVARCHAR(255),
thoi_gian_xac_nhan DATETIME,
thoi_gian_dang_giao DATETIME,
thoi_gian_hoan_thanh DATETIME,
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME,
FOREIGN KEY (id_khuyen_mai) REFERENCES khuyen_mai(id_khuyen_mai)  ON DELETE CASCADE,
FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung)  ON DELETE CASCADE,
FOREIGN KEY (id_khach_le) REFERENCES khach_le(id_khach_le)  ON DELETE SET NULL
)
GO
CREATE TABLE chi_tiet_don_hang(
id_chi_tiet_don_hang INT PRIMARY KEY IDENTITY(1,1),
id_don_hang INT NOT NULL,
id_san_pham_chi_tiet INT NOT NULL,
so_luong_mua INT NOT NULL,
gia_ban_thoi_diem DECIMAL(18,2) NOT NULL,
tong_tien_mot_san_pham DECIMAL(18,2) NOT NULL,
FOREIGN KEY (id_don_hang) REFERENCES don_hang(id_don_hang),
FOREIGN KEY (id_san_pham_chi_tiet) REFERENCES san_pham_chi_tiet(id_san_pham_chi_tiet)  ON DELETE CASCADE
)
GO
-- Bảng lưu thông tin đơn hàng tạm thời cho SQL Server
CREATE TABLE don_hang_tam (
  id BIGINT IDENTITY(1,1) PRIMARY KEY,           
  ma_tam NVARCHAR(255) NOT NULL UNIQUE,           
  thong_tin_don_hang NVARCHAR(MAX),              
  thoi_gian_tao BIGINT NULL,                      
  da_su_dung BIT DEFAULT 0                         
);
GO
CREATE TABLE serial(
id_serial INT PRIMARY KEY IDENTITY(1,1),
id_san_pham_chi_tiet INT NOT NULL,
id_chi_tiet_don_hang INT NULL,
so_serial VARCHAR(100),
ngay_ban DATETIME,
trang_thai NVARCHAR(255) NOT NULL,
FOREIGN KEY (id_san_pham_chi_tiet) REFERENCES san_pham_chi_tiet(id_san_pham_chi_tiet) ON DELETE CASCADE,
FOREIGN KEY (id_chi_tiet_don_hang) REFERENCES chi_tiet_don_hang(id_chi_tiet_don_hang)
)
GO
CREATE TABLE gio_hang(
id_gio_hang INT PRIMARY KEY IDENTITY(1,1),
id_nguoi_dung INT NOT NULL,
id_san_pham_chi_tiet INT NOT NULL,
so_luong_mua INT DEFAULT 1 NOT NULL,
gia_luc_them DECIMAL(18,2),
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME,
trang_thai NVARCHAR(255),
FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung) ON DELETE CASCADE,
FOREIGN KEY (id_san_pham_chi_tiet) REFERENCES san_pham_chi_tiet(id_san_pham_chi_tiet)  ON DELETE CASCADE
)
GO
-- Tạo bảng tra_hang
CREATE TABLE tra_hang (
    id_tra_hang INT PRIMARY KEY IDENTITY(1,1),
    id_don_hang INT NOT NULL,
    id_nguoi_dung INT NOT NULL,
    ngay_tra DATETIME DEFAULT GETDATE(),
    ly_do NVARCHAR(255) NOT NULL,
    trang_thai NVARCHAR(50) NOT NULL CHECK (trang_thai IN (N'Chờ xử lý', N'Đã xác nhận', N'Từ chối')),
    so_tien_hoan DECIMAL(18,2) NOT NULL CHECK (so_tien_hoan >= 0),
    FOREIGN KEY (id_don_hang) REFERENCES don_hang(id_don_hang) ON DELETE CASCADE,
    FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung) ON DELETE NO ACTION
)
GO
CREATE TABLE bao_hanh (
    id_bao_hanh INT IDENTITY(1,1) PRIMARY KEY,
    ten_khach_hang   NVARCHAR(255) NOT NULL,
    so_dien_thoai VARCHAR(20)  NOT NULL,
    email VARCHAR(100),
    dia_chi VARCHAR(255),
    ngay_mua DATE,
    ngay_dang_ky DATETIME DEFAULT GETDATE(),
    trang_thai NVARCHAR(30) DEFAULT N'Chờ xác nhận',
    noi_dung_phan_hoi NVARCHAR(MAX),
    so_serial VARCHAR(100) NOT NULL,
    ma_don_hang VARCHAR(255)
);
GO
CREATE TABLE danh_gia_san_pham(
id_danh_gia INT PRIMARY KEY IDENTITY(1,1),
id_nguoi_dung INT,
id_san_pham_chi_tiet INT,
id_chi_tiet_don_hang INT,
so_sao INT,
noi_dung NVARCHAR(255) NOT NULL,
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_sua DATETIME,
trang_thai_phe_duyet NVARCHAR(255) NOT NULL,
FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung) ON DELETE CASCADE,
FOREIGN KEY(id_san_pham_chi_tiet) REFERENCES san_pham_chi_tiet(id_san_pham_chi_tiet)  ON DELETE CASCADE,
FOREIGN KEY(id_chi_tiet_don_hang) REFERENCES chi_tiet_don_hang(id_chi_tiet_don_hang)
)
GO
CREATE TABLE tin_tuc (
id_tin_tuc INT PRIMARY KEY IDENTITY(1,1),
tieu_de NVARCHAR(255) NOT NULL,
noi_dung NVARCHAR(MAX) NOT NULL,
hinh_anh NVARCHAR(MAX),
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME,
ngay_dang DATETIME,
id_nguoi_dung INT NOT NULL,
trang_thai NVARCHAR(50) DEFAULT N'Nháp',
FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung)
)
GO
CREATE TABLE gioi_thieu_cong_ty(
id_gioi_thieu_cong_ty INT IDENTITY(1,1),
ten_cong_ty NVARCHAR(255) NOT NULL,
dia_chi  NVARCHAR(255) NOT NULL,
so_dien_thoai VARCHAR(30) NOT NULL,
email VARCHAR(255) NOT NULL,
website VARCHAR(255),
ngay_tao DATETIME DEFAULT GETDATE(),
ngay_update DATETIME,
trang_thai NVARCHAR(30) DEFAULT N'Chưa xử lý'
)
GO
CREATE TABLE lien_he_khach_hang(
id_lien_he_khach_hang INT IDENTITY(1,1),
ten_nguoi_gui NVARCHAR(255) NOT NULL,
email_nguoi_gui VARCHAR(255) NOT NULL,
so_dien_thoai VARCHAR(50),
noi_dung NVARCHAR(MAX) NOT NULL,
phan_hoi NVARCHAR(MAX),
trang_thai NVARCHAR(50) DEFAULT N'Chờ xử lý',
ngay_tao DATETIME DEFAULT GETDATE()
)
	GO
INSERT INTO thuong_hieu (ma_thuong_hieu,ten_thuong_hieu, xuat_xu, mo_ta, logo, ngay_tao, ngay_update)
VALUES
('TH001',N'Casio', N'Nhật Bản', N'Thương hiệu nổi tiếng', N'logo_casio.png', GETDATE(), '2025-01-01 10:00:00'),
('TH002',N'Rolex', N'Thụy Sĩ', N'Thương hiệu xa xỉ', N'logo_rolex.png', GETDATE(), '2025-01-01 10:00:00'),
('TH003',N'Citizen', N'Nhật Bản', N'Thương hiệu nổi tiếng', N'logo_citizen.png', GETDATE(),'2025-01-01 10:00:00'),
('TH004',N'Omega', N'Thụy Sĩ', N'Thương hiệu nổi tiếng', N'logo_omega.png', GETDATE(), '2025-01-01 10:00:00'),
('TH005',N'Tissot', N'Thụy Sĩ', N'Thương hiệu xa xỉ', N'logo_tissot.png', GETDATE(), '2025-01-01 10:00:00'),
('TH006',N'Seiko', N'Nhật Bản', N'Thương hiệu nổi tiếng', N'logo_seiko.png', GETDATE(), '2025-01-01 10:00:00'),
('TH007',N'Orient', N'Nhật Bản', N'Thương hiệu nổi tiếng', N'logo_orient.png', GETDATE(), '2025-01-01 10:00:00'),
('TH008',N'Daniel Wellington', N'Thụy Điển', N'Thương hiệu đồng hồ thời trang', N'logo_dw.png', GETDATE(), '2025-01-01 10:00:00'),
('TH009',N'Fossil', N'Mỹ', N'Thương hiệu đồng hồ thời trang', N'logo_fossil.png', GETDATE(), '2025-01-01 10:00:00'),
('TH0010',N'Longines', N'Thụy Sĩ', N'Thương hiệu nổi tiếng', N'logo_longines.png', GETDATE(), '2025-01-01 10:00:00'),
('TH0011',N'Hublot', N'Thụy Sĩ', N'Thương hiệu xa xỉ', N'logo_hublot.png', GETDATE(), '2025-01-01 10:00:00'),
('TH0012',N'Cartier', N'Pháp', N'Thương hiệu xa xỉ', N'logo_cartier.png', GETDATE(), '2025-01-01 10:00:00'),
('TH0013',N'Patek Philippe', N'Thụy Sĩ', N'Thương hiệu xa xỉ', N'logo_patek.png', GETDATE(), '2025-01-01 10:00:00'),
('TH0014',N'Breguet', N'Thụy Sĩ', N'Thương hiệu xa xỉ', N'logo_breguet.png', GETDATE(), '2025-01-01 10:00:00'),
('TH0015',N'Vacheron Constantin', N'Thụy Sĩ', N'Thương hiệu xa xỉ', N'logo_vacheron.png', GETDATE(), '2025-01-01 10:00:00'),
('TH0016',N'Audemars Piguet', N'Thụy Sĩ', N'Thương hiệu xa xỉ', N'logo_ap.png', GETDATE(), '2025-01-01 10:00:00'),
('TH0017',N'Jaeger-LeCoultre', N'Thụy Sĩ', N'Thương hiệu xa xỉ', N'logo_jlc.png', GETDATE(), '2025-01-01 10:00:00'),
('TH0018',N'Blancpain', N'Thụy Sĩ', N'Thương hiệu xa xỉ', N'logo_blancpain.png', GETDATE(), '2025-01-01 10:00:00'),
('TH0019',N'Tag Heuer', N'Thụy Sĩ', N'Thương hiệu xa xỉ', N'logo_tagheuer.png', GETDATE(), '2025-01-01 10:00:00');
GO
INSERT INTO danh_muc (ma_danh_muc,ten_danh_muc, trang_thai,anh_danh_muc, ngay_tao, ngay_update)
VALUES
('DM001',N'Đồng hồ truyền thống', N'Hoạt động',N'rolex_xanh.webp', GETDATE(),'2025-01-01 10:00:00'),
('DM002',N'Đồng hồ thông minh', N'Hoạt động',N'rolex_xanh.webp', GETDATE(), '2025-01-01 10:00:00'),
('DM003',N'Đồng hồ thể thao', N'Hoạt động',N'rolex_xanh.webp', GETDATE(), '2025-01-01 10:00:00'),
('DM004',N'Đồng hồ lặn', N'Hoạt động', N'rolex_xanh.webp',GETDATE(), '2025-01-01 10:00:00'),
('DM005',N'Đồng hồ thời trang', N'Hoạt động', N'rolex_xanh.webp',GETDATE(), '2025-01-01 10:00:00'),
('DM006',N'Đồng hồ cổ điển', N'Hoạt động',N'rolex_xanh.webp', GETDATE(), '2025-01-01 10:00:00');
GO
INSERT INTO bo_may (ma_bo_may,ten_bo_may, xuat_xu_bo_may, mo_ta_bo_may, ngay_tao, ngay_update)
VALUES
('BM001',N'Quartz', N'Nhật Bản', N'Bộ máy sử dụng pin, độ chính xác cao, phổ biến nhất hiện nay.', GETDATE(), '2025-01-01 10:00:00'),
('BM002',N'Automatic', N'Thụy Sĩ', N'Bộ máy cơ tự động lên dây cót khi đeo, không cần pin.', GETDATE(), '2025-01-01 10:00:00'),
('BM003',N'Mechanical', N'Đức', N'Bộ máy cơ lên dây bằng tay, truyền thống và tinh tế.', GETDATE(), '2025-01-01 10:00:00'),
('BM004',N'Solar', N'Nhật Bản', N'Bộ máy sử dụng năng lượng mặt trời, thân thiện môi trường.', GETDATE(), '2025-01-01 10:00:00'),
('BM005',N'Kinetic', N'Nhật Bản', N'Kết hợp giữa cơ khí và pin, sạc bằng chuyển động cổ tay.', GETDATE(), '2025-01-01 10:00:00'),
('BM006',N'Spring Drive', N'Thụy Sĩ', N'Công nghệ độc quyền của Seiko, kết hợp cơ học và điện tử.', GETDATE(), '2025-01-01 10:00:00');

INSERT INTO san_pham(id_thuong_hieu, ma_san_pham, ten_san_pham, ngay_san_xuat, tinh_nang, bao_hanh, be_day_mat_so, chat_lieu_kinh, 
    hinh_dang, chat_lieu_than_may, duong_kinh_mat_so, noi_san_xuat, do_chong_nuoc, trang_thai, anh_san_pham, 
    id_danh_muc, id_bo_may, ngay_tao, ngay_update)
VALUES
(2, 'SP001', N'Rolex tank-Automatic', '2023-01-15', N'Chống nước, bấm giờ', N'12 tháng', N'5mm', N'Kính cường lực', 
 N'Tròn', N'Thép không gỉ', N'40mm', N'Việt Nam', '50m', N'Đang bán', 'rolex_xanh.webp', 1, 1, GETDATE(),'2025-01-01 10:00:00'),

(4, 'SP002', N'Omega guili6788', '2022-12-05', N'Chống xước, chống nước', N'24 tháng', N'4mm', N'Kính sapphire', 
 N'Hình oval', N'Thép không gỉ', N'35mm', N'Nhật Bản', '30m', N'Đang bán', 'Omega-Seamaster300m.webp', 2, 2, GETDATE(),'2025-01-01 10:00:00'),

(13, 'SP003', N'Patekphilippe evenge', '2023-03-20', N'Chống sốc, nhẹ', N'6 tháng', N'3mm', N'Kính nhựa', 
 N'Hình chữ nhật', N'Nhựa cao cấp', N'30mm', N'Trung Quốc', '10m', N'Đang bán', 'PatekPhilippe-Aquanaut-5167A.webp', 3, 1, GETDATE(),'2025-01-01 10:00:00'),

 (17, 'SP004', N'Tudor BlackBayGMT', '2023-01-15', N'Chống nước, bấm giờ', N'12 tháng', N'5mm', N'Kính cường lực', 
 N'Tròn', N'Thép không gỉ', N'40mm', N'Việt Nam', '50m', N'Đang bán', 'Tudor-BlackBayGMT.webp', 1, 1, GETDATE(),'2025-01-01 10:00:00'),

(5, 'SP005', N'Tissot PRX T137407', '2022-12-05', N'Chống xước, chống nước', N'24 tháng', N'4mm', N'Kính sapphire', 
 N'Hình oval', N'Thép không gỉ', N'35mm', N'Nhật Bản', '30m', N'Đang bán', 'Tissot_PRX_T137407_1.webp', 2, 2, GETDATE(),'2025-01-01 10:00:00'),

(4, 'SP006', N'Omega Seamaster300m', '2023-03-20', N'Chống sốc, nhẹ', N'6 tháng', N'3mm', N'Kính nhựa', 
 N'Hình chữ nhật', N'Nhựa cao cấp', N'30mm', N'Trung Quốc', '10m', N'Đang bán', 'Omega-Seamaster300m.webp', 3, 1, GETDATE(),'2025-01-01 10:00:00'),

 (2, 'SP007', N'Rolex tank 09777ut', '2023-01-15', N'Chống nước, bấm giờ', N'12 tháng', N'5mm', N'Kính cường lực', 
 N'Tròn', N'Thép không gỉ', N'40mm', N'Việt Nam', '50m', N'Đang bán', 'rolex_xanh.webp', 1, 1, GETDATE(),'2025-01-01 10:00:00'),

(4, 'SP008', N'Omega sandemax03', '2022-12-05', N'Chống xước, chống nước', N'24 tháng', N'4mm', N'Kính sapphire', 
 N'Hình oval', N'Thép không gỉ', N'35mm', N'Nhật Bản', '30m', N'Đang bán', 'Omega-Seamaster300m.webp', 2, 2, GETDATE(),'2025-01-01 10:00:00'),

(13, 'SP009', N'Patekphilippe TY64452', '2023-03-20', N'Chống sốc, nhẹ', N'6 tháng', N'3mm', N'Kính nhựa', 
 N'Hình chữ nhật', N'Nhựa cao cấp', N'30mm', N'Trung Quốc', '10m', N'Đang bán', 'PatekPhilippe-Aquanaut-5167A.webp', 3, 1, GETDATE(),'2025-01-01 10:00:00'),

 (17, 'SP0010', N'Tudor Blink098', '2023-01-15', N'Chống nước, bấm giờ', N'12 tháng', N'5mm', N'Kính cường lực', 
 N'Tròn', N'Thép không gỉ', N'40mm', N'Việt Nam', '50m', N'Đang bán', 'Tudor-BlackBayGMT.webp', 1, 1, GETDATE(),'2025-01-01 10:00:00'),

(5, 'SP0011', N'Tissot PRX U5463', '2022-12-05', N'Chống xước, chống nước', N'24 tháng', N'4mm', N'Kính sapphire', 
 N'Hình oval', N'Thép không gỉ', N'35mm', N'Nhật Bản', '30m', N'Đang bán', 'Tissot_PRX_T137407_1.webp', 2, 2, GETDATE(),'2025-01-01 10:00:00'),

(4, 'SP0012', N'Omega Amasdialoa 778', '2023-03-20', N'Chống sốc, nhẹ', N'6 tháng', N'3mm', N'Kính nhựa', 
 N'Hình chữ nhật', N'Nhựa cao cấp', N'30mm', N'Trung Quốc', '10m', N'Đang bán', 'Omega-Seamaster300m.webp', 3, 1, GETDATE(),'2025-01-01 10:00:00'),

 (2, 'SP0013', N'Rolex anioma 043', '2023-01-15', N'Chống nước, bấm giờ', N'12 tháng', N'5mm', N'Kính cường lực', 
 N'Tròn', N'Thép không gỉ', N'40mm', N'Việt Nam', '50m', N'Đang bán', 'rolex_xanh.webp', 1, 1, GETDATE(),'2025-01-01 10:00:00'),

(4, 'SP0014', N'Omega oliver date02', '2022-12-05', N'Chống xước, chống nước', N'24 tháng', N'4mm', N'Kính sapphire', 
 N'Hình oval', N'Thép không gỉ', N'35mm', N'Nhật Bản', '30m', N'Đang bán', 'Omega-Seamaster300m.webp', 2, 2, GETDATE(),'2025-01-01 10:00:00'),

(13, 'SP0015', N'Patekphilippe genever date534', '2023-03-20', N'Chống sốc, nhẹ', N'6 tháng', N'3mm', N'Kính nhựa', 
 N'Hình chữ nhật', N'Nhựa cao cấp', N'30mm', N'Trung Quốc', '10m', N'Đang bán', 'PatekPhilippe-Aquanaut-5167A.webp', 3, 1, GETDATE(),'2025-01-01 10:00:00'),

 (17, 'SP0016', N'Tudor Black gui3', '2023-01-15', N'Chống nước, bấm giờ', N'12 tháng', N'5mm', N'Kính cường lực', 
 N'Tròn', N'Thép không gỉ', N'40mm', N'Việt Nam', '50m', N'Đang bán', 'Tudor-BlackBayGMT.webp', 1, 1, GETDATE(),'2025-01-01 10:00:00'),

(5, 'SP0017', N'Tissot PRX Yu37', '2022-12-05', N'Chống xước, chống nước', N'24 tháng', N'4mm', N'Kính sapphire', 
 N'Hình oval', N'Thép không gỉ', N'35mm', N'Nhật Bản', '30m', N'Đang bán', 'Tissot_PRX_T137407_1.webp', 2, 2, GETDATE(),'2025-01-01 10:00:00'),

(4, 'SP0018', N'Omega date mack', '2023-03-20', N'Chống sốc, nhẹ', N'6 tháng', N'3mm', N'Kính nhựa', 
 N'Hình chữ nhật', N'Nhựa cao cấp', N'30mm', N'Trung Quốc', '10m', N'Đang bán', 'Omega-Seamaster300m.webp', 3, 1, GETDATE(),'2025-01-01 10:00:00'),

 (2, 'SP0019', N'Rolex date647', '2023-01-15', N'Chống nước, bấm giờ', N'12 tháng', N'5mm', N'Kính cường lực', 
 N'Tròn', N'Thép không gỉ', N'40mm', N'Việt Nam', '50m', N'Đang bán', 'rolex_xanh.webp', 1, 1, GETDATE(),'2025-01-01 10:00:00'),

(4, 'SP0020', N'Omega khiu743', '2022-12-05', N'Chống xước, chống nước', N'24 tháng', N'4mm', N'Kính sapphire', 
 N'Hình oval', N'Thép không gỉ', N'35mm', N'Nhật Bản', '30m', N'Đang bán', 'Omega-Seamaster300m.webp', 2, 2, GETDATE(),'2025-01-01 10:00:00'),

(13, 'SP0021', N'Patekphilippe teauc43', '2023-03-20', N'Chống sốc, nhẹ', N'6 tháng', N'3mm', N'Kính nhựa', 
 N'Hình chữ nhật', N'Nhựa cao cấp', N'30mm', N'Trung Quốc', '10m', N'Đang bán', 'PatekPhilippe-Aquanaut-5167A.webp', 3, 1, GETDATE(),'2025-01-01 10:00:00'),

 (17, 'SP0022', N'Tudor White 360', '2023-01-15', N'Chống nước, bấm giờ', N'12 tháng', N'5mm', N'Kính cường lực', 
 N'Tròn', N'Thép không gỉ', N'40mm', N'Việt Nam', '50m', N'Đang bán', 'Tudor-BlackBayGMT.webp', 1, 1, GETDATE(),'2025-01-01 10:00:00'),

(5, 'SP0023', N'Tissot PRX ww34', '2022-12-05', N'Chống xước, chống nước', N'24 tháng', N'4mm', N'Kính sapphire', 
 N'Hình oval', N'Thép không gỉ', N'35mm', N'Nhật Bản', '30m', N'Đang bán', 'Tissot_PRX_T137407_1.webp', 2, 2, GETDATE(),'2025-01-01 10:00:00'),

(4, 'SP0024', N'Omega tyt7832', '2023-03-20', N'Chống sốc, nhẹ', N'6 tháng', N'3mm', N'Kính nhựa', 
 N'Hình chữ nhật', N'Nhựa cao cấp', N'30mm', N'Trung Quốc', '10m', N'Đang bán', 'Omega-Seamaster300m.webp', 3, 1, GETDATE(),'2025-01-01 10:00:00'),

 (2, 'SP0025', N'Rolex tank y32', '2023-01-15', N'Chống nước, bấm giờ', N'12 tháng', N'5mm', N'Kính cường lực', 
 N'Tròn', N'Thép không gỉ', N'40mm', N'Việt Nam', '50m', N'Đang bán', 'rolex_xanh.webp', 1, 1, GETDATE(),'2025-01-01 10:00:00'),

(4, 'SP0026', N'Omega lity35', '2022-12-05', N'Chống xước, chống nước', N'24 tháng', N'4mm', N'Kính sapphire', 
 N'Hình oval', N'Thép không gỉ', N'35mm', N'Nhật Bản', '30m', N'Đang bán', 'Omega-Seamaster300m.webp', 2, 2, GETDATE(),'2025-01-01 10:00:00'),

(13, 'SP0027', N'Patekphilippe date y56', '2023-03-20', N'Chống sốc, nhẹ', N'6 tháng', N'3mm', N'Kính nhựa', 
 N'Hình chữ nhật', N'Nhựa cao cấp', N'30mm', N'Trung Quốc', '10m', N'Đang bán', 'PatekPhilippe-Aquanaut-5167A.webp', 3, 1, GETDATE(),'2025-01-01 10:00:00'),

 (17, 'SP0028', N'Tudor ovan45', '2023-01-15', N'Chống nước, bấm giờ', N'12 tháng', N'5mm', N'Kính cường lực', 
 N'Tròn', N'Thép không gỉ', N'40mm', N'Việt Nam', '50m', N'Đang bán', 'Tudor-BlackBayGMT.webp', 1, 1, GETDATE(),'2025-01-01 10:00:00'),

(5, 'SP0029', N'Tissot pama365', '2022-12-05', N'Chống xước, chống nước', N'24 tháng', N'4mm', N'Kính sapphire', 
 N'Hình oval', N'Thép không gỉ', N'35mm', N'Nhật Bản', '30m', N'Đang bán', 'Tissot_PRX_T137407_1.webp', 2, 2, GETDATE(),'2025-01-01 10:00:00'),

(4, 'SP0030', N'Omega Seamaty300m', '2023-03-20', N'Chống sốc, nhẹ', N'6 tháng', N'3mm', N'Kính nhựa', 
 N'Hình chữ nhật', N'Nhựa cao cấp', N'30mm', N'Trung Quốc', '10m', N'Đang bán', 'Omega-Seamaster300m.webp', 3, 1, GETDATE(),'2025-01-01 10:00:00');

 GO
 INSERT INTO mau_sac (ma_mau_sac,ten_mau_sac, ma_mau, ngay_tao, ngay_update)
VALUES 
('MS001',N'Đen','#F0F0F0',GETDATE(), '2025-01-01 10:00:00'),
('MS002',N'Trắng', '#F0F0F0', GETDATE(),  '2025-01-01 10:00:00'),
('MS003',N'Xám bạc','#F0F0F0', GETDATE(),  '2025-01-01 10:00:00'),
('MS004',N'Xanh navy','#0000FF', GETDATE(),  '2025-01-01 10:00:00'),
('MS005',N'Nâu',  '#F0F0F0',GETDATE(),  '2025-01-01 10:00:00'),
('MS006',N'Xanh lá', '#00FF00 ', GETDATE(), '2025-01-01 10:00:00'),
('MS007',N'Vàng hồng', '#FFFF00 ', GETDATE(), '2025-01-01 10:00:00'),
('MS008',N'Đỏ', '#FF0000', GETDATE(), '2025-01-01 10:00:00');
GO
INSERT INTO day_deo (ma_day_deo,ten_chat_lieu_day, mau_sac_day, kich_thuoc, ngay_tao, ngay_update)
VALUES
('DD001',N'Dây da cao cấp', N'Đen', '20mm', GETDATE(), '2025-01-01 10:00:00'),
('DD002',N'Dây thép không gỉ', N'Xám bạc', '22mm',GETDATE(), '2025-01-01 10:00:00'),
('DD003',N'Dây silicone', N'Xanh navy', '18mm', GETDATE(), '2025-01-01 10:00:00'),
('DD004',N'Dây da cá sấu', N'Nâu', '20mm',GETDATE(), '2025-01-01 10:00:00'),
('DD005',N'Dây lưới Milanese', N'Bạc', '20mm',GETDATE(), '2025-01-01 10:00:00'),
('DD006',N'Dây cao su', N'Đen', '22mm',GETDATE(), '2025-01-01 10:00:00');
GO
INSERT INTO san_pham_chi_tiet (ma_bien_the,gia_goc,gia_khuyen_mai,mo_ta_chi_tiet,hinh_anh_mac_dinh,trang_thai,id_san_pham,id_mau_sac,id_day_deo,ngay_tao,ngay_update
)
VALUES
('SPCT01', 7990000.00, 8990000.00, N'Đồng hồ dây da đen cao cấp, mặt kính chống trầy', 'rolex_xanh.webp', N'Còn hàng', 1, 1, 1, GETDATE(), '2025-01-01 10:00:00'),
('SPCT02', 8500000.00, 9500000.00, N'Đồng hồ dây da nâu sang trọng, phù hợp công sở', 'Longines-Heritage.webp', N'Còn hàng', 1, 5, 4, GETDATE(), '2025-01-01 10:00:00'),
('SPCT03', 11000000.00, 12000000.00, N'Đồng hồ thể thao chống nước 10ATM, dây thép không gỉ', 'Omega-Seamaster300m.webp', N'Còn hàng', 2, 3, 2, GETDATE(), '2025-01-01 10:00:00'),
('SPCT04', 23000000.00, 25000000.00, N'Đồng hồ sang trọng mặt vàng hồng, dây Milanese cao cấp', 'PatekPhilippe-Aquanaut-5167A.webp', N'Còn hàng', 3, 7, 5, GETDATE(), '2025-01-01 10:00:00');



 -- Bảng vai_tro
INSERT INTO vai_tro (ten_vai_tro, ngay_update, mo_ta)
VALUES 
(N'Quản trị viên', '2022-01-01', N'Toàn quyền hệ thống'),
(N'Nhân viên bán hàng', '2022-01-01', N'Quản lý bán hàng'),
(N'Quản lý kho', '2022-01-01', N'Quản lý sản phẩm và tồn kho'),
(N'Khách hàng', '2022-01-01', N'Người dùng mua hàng');

-- Bảng quyen_han
INSERT INTO quyen_han (ten_quyen_han, ngay_update)
VALUES 
(N'Thêm sản phẩm', '2022-01-01'),
(N'Sửa sản phẩm', '2022-01-01'),
(N'Xóa sản phẩm', '2022-01-01'),
(N'Thêm biến thể', '2022-01-01'),
(N'Sửa biến thể', '2022-01-01'),
(N'Xóa biến thể', '2022-01-01'),
(N'Xác nhận đơn hàng', '2022-01-01'),
(N'Đang giao đơn hàng', '2022-01-01'),
(N'Hoàn thành đơn hàng', '2022-01-01'),
(N'Hủy đơn hàng', '2022-01-01');

-- Bảng vai_tro_quyen_han
INSERT INTO vai_tro_quyen_han (id_vai_tro, id_quyen_han)
VALUES 
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7),(1, 8),(1, 9), (1, 10), -- Admin có tất cả quyền
(2, 7), (2, 8), (2, 9),  -- Nhân viên bán hàng
(3, 1), (3, 2), (3, 4), (3, 5);  -- Quản lý kho

-- Bảng nguoi_dung
INSERT INTO nguoi_dung (ma_nguoi_dung, ten_dang_nhap, ho_ten, mat_khau, email, so_dien_thoai,  gioi_tinh, ngay_sinh, ngay_update, id_vai_tro, dia_chi,phan_loai, trang_thai
)
VALUES
(N'AD001', 'luusontruong', N'Lưu Sơn Trường', 'admin123', 'truonglsph48958@gmail.com', '0987654321', 1, '1980-01-01', '2022-01-01', 1, N'Hà Nội', N'NHANVIEN', N'Hoạt động'),
(N'NV001', 'nhanvien1', N'Trần Thị Nhân Viên', 'nv123456', 'nhanvien1@example.com', '0912345678', 0, '1990-05-15', '2022-01-01', 2, N'Hồ Chí Minh', N'NHANVIEN', N'Hoạt động'),
(N'QLK001', 'qlk123456', N'Trường', 'qlk123456', 'luusontruong571@gmail.com', '0967890123', 0, '1988-11-30', '2022-01-01', 3, N'Hải Phòng',  N'THUONG',N'Hoạt động'),
(N'KH001', 'khachHang1', N'Trường', 'kha123456', 'luutruong571@gmail.com', '0967890122', 0, '1988-11-30', '2022-01-01', 4, N'Hải Phòng', N'THUONG', N'Hoạt động'),
(N'KH002', 'khachhang2', N'Võ Văn Khách Hàng', 'kh123456', 'khachhang@example.com', '0934567890', 1, '1995-04-25', '2022-01-01', 4, N'Cần Thơ',  N'THUONG',N'Hoạt động');

SELECT * FROM don_hang;
SELECT * FROM anh_dong_ho;
SELECT * FROM quyen_han;
SELECT * FROM serial;
SELECT * FROM vai_tro_quyen_han;

  SELECT * FROM nguoi_dung;
    SELECT * FROM san_pham_chi_tiet;
	SELECT * FROM khuyen_mai_nguoi_dung;
		SELECT * FROM khuyen_mai;
		SELECT * FROM don_hang;
		SELECT * FROM bao_hanh;
		SELECT * FROM serial;
		SELECT COALESCE(SUM(spct.gia_goc * ctdh.so_luong_mua), 0) as tong_tien_nhap FROM chi_tiet_don_hang ctdh INNER JOIN san_pham_chi_tiet spct ON ctdh.id_san_pham_chi_tiet = spct.id_san_pham_chi_tiet INNER JOIN don_hang dh ON ctdh.id_don_hang = dh.id_don_hang WHERE dh.trang_thai_don_hang = 'Hoàn thành' AND YEAR(dh.ngay_tao) = 2025
