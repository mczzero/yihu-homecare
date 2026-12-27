export type Role = 'CUSTOMER' | 'ADMIN' | 'STAFF'
export type ItemType = 'SERVICE' | 'PRODUCT' | 'PACKAGE'

export interface UserInfo {
  id: number
  username: string
  nickname: string
  phone: string
  role: Role
  status: number
  createdAt: string
}

export interface LoginResponse {
  token: string
  user: UserInfo
}

export interface Category {
  id: number
  name: string
  code?: string
  description?: string
  icon?: string
  sortOrder: number
  status: number
}

export interface ServiceItem {
  id: number
  categoryId: number
  categoryName: string
  name: string
  subtitle: string
  description: string
  price: number
  originalPrice: number
  unit: string
  duration: number | null
  suitableFor: string
  serviceScope: string
  steps: string
  coverKey: string
  tags: string
  rating: number
  sales: number
  status: number
  isFeatured: number
  createdAt?: string
  updatedAt?: string
}

export interface Product {
  id: number
  categoryId: number
  categoryName: string
  name: string
  subtitle: string
  description: string
  price: number
  originalPrice: number
  stock: number
  unit: string
  coverKey: string
  tags: string
  sales: number
  status: number
  isFeatured: number
  createdAt?: string
  updatedAt?: string
}

export interface CarePackage {
  id: number
  name: string
  subtitle: string
  description: string
  price: number
  originalPrice: number
  unit: string
  period: string
  coverKey: string
  tags: string
  highlights: string
  sales: number
  status: number
  isFeatured: number
  createdAt?: string
  updatedAt?: string
}

export interface CatalogItemView {
  id: number
  itemType: ItemType
  name: string
  subtitle: string
  description: string
  price: number
  originalPrice: number
  unit: string
  coverKey: string
  status: number
  stock: number | null
  duration: number | null
  categoryId: number | null
  categoryName: string
}

export interface PackageLine {
  itemType: ItemType
  itemId: number
  quantity: number
  detail: CatalogItemView
}

export interface PackageDetail {
  packageInfo: CarePackage
  items: PackageLine[]
}

export interface HomeData {
  categories: Category[]
  featuredServices: ServiceItem[]
  featuredProducts: Product[]
  packages: CarePackage[]
  stats: {
    serviceCount: number
    productCount: number
    packageCount: number
    lowStockCount: number
  }
}

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
}

export interface Address {
  id: number
  userId: number
  contactName: string
  contactPhone: string
  region: string
  detail: string
  tag: string
  isDefault: number
  createdAt?: string
  updatedAt?: string
}

export interface FamilyMember {
  id: number
  userId: number
  name: string
  relation: string
  gender: string
  age: number
  phone: string
  allergies: string
  medicalHistory: string
  mobility: string
  careNotes: string
  createdAt?: string
  updatedAt?: string
}

export interface Favorite {
  id: number
  userId: number
  targetType: ItemType
  targetId: number
  createdAt: string
}

export interface CartLine {
  id: number
  itemType: ItemType
  itemId: number
  name: string
  subtitle: string
  unit: string
  coverKey: string
  price: number
  quantity: number
  stock: number | null
  valid: boolean
  subtotal: number
}

export interface CartView {
  items: CartLine[]
  totalQuantity: number
  totalAmount: number
}

export type OrderStatus =
  | 'PENDING_PAYMENT'
  | 'PAID'
  | 'ASSIGNED'
  | 'IN_SERVICE'
  | 'COMPLETED'
  | 'CANCELLED'
  | 'REFUNDING'
  | 'REFUNDED'

export interface CareOrder {
  id: number
  orderNo: string
  idempotencyKey?: string | null
  userId: number
  userName: string
  orderType: 'SERVICE' | 'PRODUCT' | 'MIXED'
  status: OrderStatus
  addressId: number | null
  addressText: string
  contactName: string
  contactPhone: string
  appointmentDate: string | null
  appointmentTime: string | null
  familyMemberId: number | null
  patientName: string
  healthSnapshot: string | null
  serviceNote: string | null
  itemsAmount: number
  discountAmount: number
  payableAmount: number
  paidMethod: string | null
  paidAt: string | null
  caregiverId: number | null
  caregiverName: string | null
  refundReason: string | null
  refundPrevStatus: string | null
  refundRemark: string | null
  refundRequestedAt: string | null
  refundedAt: string | null
  completedAt: string | null
  cancelReason: string | null
  cancelledAt: string | null
  reviewed: number
  createdAt: string
  updatedAt: string
}

export interface OrderItem {
  id: number
  orderId: number
  itemType: ItemType
  itemId: number
  name: string
  subtitle: string
  unit: string
  coverKey: string
  price: number
  quantity: number
  subtotal: number
  duration: number | null
  categoryId: number | null
  categoryName: string
}

export interface OrderLog {
  id: number
  orderId: number
  action: string
  title: string
  detail: string
  operator: string
  createdAt: string
}

export interface Assignment {
  id: number
  orderId: number
  orderNo: string
  userId: number
  userName: string
  caregiverId: number
  caregiverName: string
  addressText: string
  contactName: string
  contactPhone: string
  patientName: string
  healthSnapshot: string | null
  serviceNote: string | null
  itemSummary: string
  appointmentDate: string | null
  appointmentTime: string | null
  status: 'ASSIGNED' | 'ACCEPTED' | 'STARTED' | 'COMPLETED' | 'CANCELLED'
  assignedAt: string
  acceptedAt: string | null
  startedAt: string | null
  completedAt: string | null
}

export interface ServiceRecord {
  id: number
  orderId: number
  assignmentId: number
  caregiverId: number
  summary: string
  vitalSigns: string | null
  healthObservation: string | null
  advice: string | null
  actualDuration: number
  servedAt: string
}

export interface AssignmentDetail {
  assignment: Assignment
  record: ServiceRecord | null
}

export interface OrderView {
  order: CareOrder
  items: OrderItem[]
  logs: OrderLog[] | null
  assignment: AssignmentDetail | null
}

export interface Review {
  id: number
  orderId: number
  userId: number
  userName: string
  itemType: ItemType
  itemId: number
  itemName: string
  rating: number
  content: string
  tags: string
  reply: string | null
  status: number
  createdAt: string
  updatedAt: string
}

export interface ReviewPage {
  average: number
  count: number
  records: Review[]
}

export interface Caregiver {
  id: number
  userId: number
  name: string
  title: string
  specialties: string
  tags: string
  certifications: string
  intro: string
  years: number
  rating: number
  ordersCount: number
  avatarColor: string
  status: number
  createdAt?: string
  updatedAt?: string
}

export interface StaffOverview {
  caregiver: Caregiver
  assignments: Assignment[]
  stats: {
    pendingAccept: number
    accepted: number
    inService: number
    completed: number
    today: number
  }
}

export interface DashboardSummary {
  totalOrders: number
  todayOrders: number
  totalRevenue: number
  todayRevenue: number
  customerCount: number
  newCustomersThisMonth: number
  pendingDispatch: number
  pendingRefund: number
  inService: number
  todayAppointments: number
  lowStockCount: number
  completedOrders: number
  completionRate: number
}

export interface DashboardView {
  summary: DashboardSummary
  trend: { date: string; revenue: number; orders: number }[]
  categories: { name: string; amount: number; orders: number }[]
  staff: { id: number; name: string; title: string; avatarColor: string; completedOrders: number; revenue: number; rating: number; status: number }[]
  statuses: { status: string; count: number }[]
  lowStock: Product[]
  recentOrders: OrderView[]
}
