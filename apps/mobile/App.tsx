import React, { useMemo, useState } from 'react';
import {
  FlatList,
  Pressable,
  SafeAreaView,
  ScrollView,
  StatusBar,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';

const COLORS = {
  bg: '#F7F8F5',
  surface: '#FFFFFF',
  card: '#F1F5F2',
  brand: '#C9F16A',
  brandDark: '#1E2A17',
  text: '#1A1A1A',
  muted: '#6B6B6B',
  border: '#E5E7E3',
  success: '#1D8F5F',
  warning: '#E7A82D',
  danger: '#C84E4E',
};

const tabs = [
  { key: 'home', label: 'الرئيسية' },
  { key: 'requests', label: 'طلباتي' },
  { key: 'browse', label: 'تصفح' },
  { key: 'messages', label: 'رسائل' },
  { key: 'profile', label: 'ملفي' },
] as const;

type TabKey = (typeof tabs)[number]['key'];

type Service = {
  id: string;
  name: string;
  icon: string;
  subtitle: string;
  price: string;
};

type RequestItem = {
  id: string;
  title: string;
  status: string;
  budget: string;
  time: string;
};

type OfferItem = {
  id: string;
  provider: string;
  price: string;
  eta: string;
  note: string;
};

type MessageItem = {
  id: string;
  sender: string;
  text: string;
  time: string;
};

const services: Service[] = [
  { id: 'plumbing', name: 'سباكة', icon: '💧', subtitle: 'إصلاحات منزلية', price: 'من 150 درهم' },
  { id: 'electric', name: 'كهرباء', icon: '🔌', subtitle: 'تجهيزات ونجارة', price: 'من 200 درهم' },
  { id: 'cleaning', name: 'تنظيف', icon: '🧹', subtitle: 'المنزل والمكتب', price: 'من 120 درهم' },
  { id: 'painting', name: 'دهان', icon: '🎨', subtitle: 'طلي وجلي', price: 'من 250 درهم' },
  { id: 'repair', name: 'إصلاح', icon: '🛠️', subtitle: 'أثاث ومفروشات', price: 'من 180 درهم' },
  { id: 'moving', name: 'نقل', icon: '📦', subtitle: 'أثاث وتعبئة', price: 'من 350 درهم' },
];

const requests: RequestItem[] = [
  { id: 'r1', title: 'إصلاح صنبور المطبخ', status: 'قيد التنفيذ', budget: '350 درهم', time: 'اليوم 18:00' },
  { id: 'r2', title: 'تركيب ثلاجة جديدة', status: 'في انتظار العروض', budget: '600 درهم', time: 'غدًا' },
  { id: 'r3', title: 'تزيين غرفة نوم', status: 'مكتمل', budget: '1400 درهم', time: 'أمس' },
];

const offers: OfferItem[] = [
  { id: 'o1', provider: 'Khalid', price: '320 درهم', eta: '90 دقيقة', note: 'أعطيك ضمان 6 أشهر' },
  { id: 'o2', provider: 'Youssef', price: '360 درهم', eta: '60 دقيقة', note: 'أعطيك صيانة كاملة' },
  { id: 'o3', provider: 'Salma', price: '300 درهم', eta: '75 دقيقة', note: 'نفذ اليوم في أقرب وقت' },
];

const messages: MessageItem[] = [
  { id: 'm1', sender: 'Khalid', text: 'استلمت تفاصيل الطلب، يمكنني البدء بعد 30 دقيقة.', time: 'منذ 12 دقيقة' },
  { id: 'm2', sender: 'Admin', text: 'تم اعتماد طلبك بنجاح في النظام.', time: 'اليوم' },
  { id: 'm3', sender: 'Youssef', text: 'أحتاج مقياس الموقع قبل التنفيذ.', time: 'أمس' },
];

function App() {
  const insets = useSafeAreaInsets();
  const [activeTab, setActiveTab] = useState<TabKey>('home');

  const tabContent = useMemo(() => {
    switch (activeTab) {
      case 'requests':
        return <RequestsScreen />;
      case 'browse':
        return <BrowseScreen />;
      case 'messages':
        return <MessagesScreen />;
      case 'profile':
        return <ProfileScreen />;
      default:
        return <HomeScreen />;
    }
  }, [activeTab]);

  return (
    <SafeAreaView style={[styles.safeArea, { paddingTop: insets.top }]}>
      <StatusBar style="dark" />
      <View style={styles.container}>
        <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
          {tabContent}
        </ScrollView>

        <View style={styles.tabBar}>
          {tabs.map((tab) => {
            const isActive = activeTab === tab.key;
            return (
              <Pressable
                key={tab.key}
                accessibilityRole="button"
                onPress={() => setActiveTab(tab.key)}
                style={[styles.tabButton, isActive && styles.tabButtonActive]}
              >
                <Text style={[styles.tabLabel, isActive && styles.tabLabelActive]}>{tab.label}</Text>
              </Pressable>
            );
          })}
        </View>
      </View>
    </SafeAreaView>
  );
}

function HomeScreen() {
  return (
    <View style={styles.screen}>
      <View style={styles.heroCard}>
        <View style={styles.heroHeaderRow}>
          <View style={styles.logoBadge}><Text style={styles.logoText}>ح</Text></View>
          <View>
            <Text style={styles.appName}>حِرْفي</Text>
            <Text style={styles.mutedSmall}>خدمات قريبة منك</Text>
          </View>
          <View style={styles.pill}><Text style={styles.pillText}>3 قريبين</Text></View>
        </View>

        <Text style={styles.heroTitle}>اختار الخدمة، اقترح الثمن، وسنرسل الطلب للمتخصصين</Text>
        <Text style={styles.heroSubtitle}>
          تطبيق عربي كامل يساعد الزبون على نشر الطلب، استقبال العروض، ومتابعة التنفيذ من خلال نفس السجل.
        </Text>
      </View>

      <View style={styles.sectionHeaderRow}>
        <Text style={styles.sectionTitle}>الأنواع الشائعة</Text>
      </View>

      <View style={styles.grid}>
        {services.map((service) => (
          <Pressable key={service.id} style={styles.serviceCard}>
            <Text style={styles.serviceIcon}>{service.icon}</Text>
            <Text style={styles.serviceName}>{service.name}</Text>
            <Text style={styles.serviceSubtitle}>{service.subtitle}</Text>
            <Text style={styles.servicePrice}>{service.price}</Text>
          </Pressable>
        ))}
      </View>

      <View style={styles.actionCard}>
        <Text style={styles.actionTitle}>إعلان طلب جديد</Text>
        <Text style={styles.actionText}>مثال: «أحتاج سباكاً نهار اليوم في الرباط»</Text>
        <Pressable style={styles.primaryButton}>
          <Text style={styles.primaryButtonText}>انشر طلبك الآن</Text>
        </Pressable>
      </View>
    </View>
  );
}

function RequestsScreen() {
  return (
    <View style={styles.screen}>
      <Text style={styles.screenHeading}>طلباتي</Text>
      {requests.map((item) => (
        <View key={item.id} style={styles.listCard}>
          <View style={styles.rowBetween}>
            <Text style={styles.listTitle}>{item.title}</Text>
            <Text style={[styles.statusPill, item.status === 'مكتمل' ? styles.green : styles.orange]}>{item.status}</Text>
          </View>
          <Text style={styles.muted}>الميزانية: {item.budget}</Text>
          <Text style={styles.muted}>الوقت: {item.time}</Text>
        </View>
      ))}
    </View>
  );
}

function BrowseScreen() {
  return (
    <View style={styles.screen}>
      <Text style={styles.screenHeading}>تصفح العروض</Text>
      {offers.map((offer) => (
        <View key={offer.id} style={styles.listCard}>
          <View style={styles.rowBetween}>
            <Text style={styles.listTitle}>{offer.provider}</Text>
            <Text style={styles.priceText}>{offer.price}</Text>
          </View>
          <Text style={styles.muted}>المدة: {offer.eta}</Text>
          <Text style={styles.offerNote}>{offer.note}</Text>
          <View style={styles.rowActions}>
            <Pressable style={styles.secondaryButton}><Text style={styles.secondaryButtonText}>رفض</Text></Pressable>
            <Pressable style={styles.primaryButtonSmall}><Text style={styles.primaryButtonText}>قبول</Text></Pressable>
          </View>
        </View>
      ))}
    </View>
  );
}

function MessagesScreen() {
  return (
    <View style={styles.screen}>
      <Text style={styles.screenHeading}>الرسائل</Text>
      {messages.map((msg) => (
        <View key={msg.id} style={styles.chatCard}>
          <Text style={styles.listTitle}>{msg.sender}</Text>
          <Text style={styles.messageText}>{msg.text}</Text>
          <Text style={styles.muted}>{msg.time}</Text>
        </View>
      ))}
    </View>
  );
}

function ProfileScreen() {
  return (
    <View style={styles.screen}>
      <Text style={styles.screenHeading}>ملفي</Text>
      <View style={styles.profileCard}>
        <View style={styles.avatar}><Text style={styles.avatarText}>س</Text></View>
        <View style={{ flex: 1 }}>
          <Text style={styles.listTitle}>سارة علي</Text>
          <Text style={styles.muted}>زبون موثوق · 4.9 نجوم</Text>
        </View>
      </View>

      <View style={styles.profileStats}>
        <View style={styles.statBox}><Text style={styles.statValue}>12</Text><Text style={styles.statLabel}>طلبات</Text></View>
        <View style={styles.statBox}><Text style={styles.statValue}>3</Text><Text style={styles.statLabel}>عروض</Text></View>
        <View style={styles.statBox}><Text style={styles.statValue}>1.8K</Text><Text style={styles.statLabel}>رصيد</Text></View>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: COLORS.bg,
  },
  container: {
    flex: 1,
    backgroundColor: COLORS.bg,
  },
  content: {
    paddingHorizontal: 18,
    paddingBottom: 96,
    paddingTop: 12,
  },
  screen: {
    flex: 1,
    gap: 16,
    direction: 'rtl',
  },
  heroCard: {
    backgroundColor: COLORS.surface,
    borderRadius: 28,
    padding: 18,
    borderWidth: 1,
    borderColor: COLORS.border,
    shadowColor: '#000',
    shadowOpacity: 0.05,
    shadowRadius: 10,
    shadowOffset: { width: 0, height: 2 },
  },
  heroHeaderRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  logoBadge: {
    width: 42,
    height: 42,
    borderRadius: 14,
    backgroundColor: COLORS.brand,
    alignItems: 'center',
    justifyContent: 'center',
  },
  logoText: {
    fontSize: 24,
    fontWeight: '900',
    color: COLORS.brandDark,
  },
  appName: {
    fontSize: 24,
    fontWeight: '900',
    color: COLORS.text,
    marginBottom: 2,
  },
  mutedSmall: {
    fontSize: 12,
    color: COLORS.muted,
  },
  pill: {
    backgroundColor: '#ECF5D8',
    borderRadius: 999,
    paddingHorizontal: 12,
    paddingVertical: 6,
  },
  pillText: {
    fontSize: 12,
    fontWeight: '700',
    color: COLORS.brandDark,
  },
  heroTitle: {
    marginTop: 18,
    fontSize: 26,
    lineHeight: 34,
    fontWeight: '900',
    color: COLORS.text,
    textAlign: 'right',
  },
  heroSubtitle: {
    marginTop: 10,
    fontSize: 14,
    lineHeight: 22,
    color: COLORS.muted,
    textAlign: 'right',
  },
  sectionHeaderRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginTop: 4,
  },
  sectionTitle: {
    fontSize: 18,
    fontWeight: '800',
    color: COLORS.text,
  },
  grid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    gap: 10,
  },
  serviceCard: {
    width: '48%',
    backgroundColor: COLORS.surface,
    borderRadius: 20,
    padding: 14,
    borderWidth: 1,
    borderColor: COLORS.border,
  },
  serviceIcon: {
    fontSize: 28,
  },
  serviceName: {
    marginTop: 10,
    fontSize: 16,
    fontWeight: '800',
    color: COLORS.text,
    textAlign: 'right',
  },
  serviceSubtitle: {
    marginTop: 4,
    fontSize: 11,
    color: COLORS.muted,
    textAlign: 'right',
  },
  servicePrice: {
    marginTop: 10,
    fontSize: 11,
    fontWeight: '700',
    color: COLORS.success,
    textAlign: 'right',
  },
  actionCard: {
    backgroundColor: COLORS.surface,
    borderRadius: 24,
    padding: 18,
    borderWidth: 1,
    borderColor: COLORS.border,
  },
  actionTitle: {
    fontSize: 18,
    fontWeight: '800',
    color: COLORS.text,
    textAlign: 'right',
  },
  actionText: {
    marginTop: 6,
    fontSize: 13,
    color: COLORS.muted,
    textAlign: 'right',
  },
  primaryButton: {
    marginTop: 16,
    backgroundColor: COLORS.brand,
    borderRadius: 14,
    paddingVertical: 14,
    alignItems: 'center',
    justifyContent: 'center',
  },
  primaryButtonSmall: {
    backgroundColor: COLORS.brand,
    borderRadius: 12,
    paddingHorizontal: 16,
    paddingVertical: 10,
    alignItems: 'center',
    justifyContent: 'center',
  },
  primaryButtonText: {
    color: COLORS.brandDark,
    fontWeight: '800',
    fontSize: 14,
  },
  secondaryButton: {
    backgroundColor: '#EEF3EF',
    borderRadius: 12,
    paddingHorizontal: 16,
    paddingVertical: 10,
    alignItems: 'center',
    justifyContent: 'center',
  },
  secondaryButtonText: {
    color: COLORS.text,
    fontWeight: '700',
    fontSize: 14,
  },
  screenHeading: {
    fontSize: 26,
    fontWeight: '900',
    color: COLORS.text,
    textAlign: 'right',
  },
  listCard: {
    backgroundColor: COLORS.surface,
    borderRadius: 20,
    padding: 16,
    borderWidth: 1,
    borderColor: COLORS.border,
    gap: 6,
  },
  chatCard: {
    backgroundColor: COLORS.surface,
    borderRadius: 18,
    padding: 14,
    borderWidth: 1,
    borderColor: COLORS.border,
    gap: 5,
  },
  rowBetween: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  listTitle: {
    fontSize: 16,
    fontWeight: '800',
    color: COLORS.text,
    textAlign: 'right',
  },
  priceText: {
    fontSize: 16,
    fontWeight: '900',
    color: COLORS.success,
  },
  muted: {
    fontSize: 12,
    color: COLORS.muted,
    textAlign: 'right',
  },
  statusPill: {
    borderRadius: 999,
    paddingHorizontal: 10,
    paddingVertical: 6,
    fontSize: 11,
    fontWeight: '800',
    overflow: 'hidden',
  },
  green: {
    backgroundColor: '#DBF7EC',
    color: COLORS.success,
  },
  orange: {
    backgroundColor: '#F9EED8',
    color: COLORS.warning,
  },
  offerNote: {
    fontSize: 12,
    color: COLORS.text,
    textAlign: 'right',
    lineHeight: 20,
  },
  rowActions: {
    marginTop: 8,
    flexDirection: 'row',
    justifyContent: 'flex-end',
    gap: 10,
  },
  messageText: {
    fontSize: 13,
    color: COLORS.text,
    lineHeight: 20,
    textAlign: 'right',
  },
  profileCard: {
    backgroundColor: COLORS.surface,
    borderRadius: 24,
    padding: 16,
    borderWidth: 1,
    borderColor: COLORS.border,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  avatar: {
    width: 52,
    height: 52,
    borderRadius: 26,
    backgroundColor: COLORS.brand,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarText: {
    fontWeight: '900',
    fontSize: 20,
    color: COLORS.brandDark,
  },
  profileStats: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    gap: 10,
  },
  statBox: {
    flex: 1,
    backgroundColor: COLORS.surface,
    borderRadius: 18,
    borderWidth: 1,
    borderColor: COLORS.border,
    paddingVertical: 16,
    alignItems: 'center',
    justifyContent: 'center',
  },
  statValue: {
    fontSize: 18,
    fontWeight: '900',
    color: COLORS.text,
  },
  statLabel: {
    marginTop: 6,
    fontSize: 12,
    color: COLORS.muted,
  },
  tabBar: {
    position: 'absolute',
    bottom: 18,
    left: 16,
    right: 16,
    backgroundColor: '#FFFFFF',
    borderRadius: 24,
    paddingVertical: 12,
    paddingHorizontal: 10,
    flexDirection: 'row',
    justifyContent: 'space-between',
    borderWidth: 1,
    borderColor: COLORS.border,
    shadowColor: '#000',
    shadowOpacity: 0.08,
    shadowRadius: 10,
    shadowOffset: { width: 0, height: 3 },
  },
  tabButton: {
    flex: 1,
    paddingVertical: 10,
    borderRadius: 14,
    alignItems: 'center',
    justifyContent: 'center',
  },
  tabButtonActive: {
    backgroundColor: COLORS.brand,
  },
  tabLabel: {
    fontSize: 12,
    fontWeight: '700',
    color: COLORS.muted,
  },
  tabLabelActive: {
    color: COLORS.brandDark,
  },
});

export default App;
