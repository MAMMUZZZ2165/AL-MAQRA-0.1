export type AcademySection = 'MALE & FEMALE' | 'MALE' | 'FEMALE';

/**
 * Strict gender & section visibility rule:
 * - Primary Admin & Co-Admin can view all sections (Male, Female, Male & Female).
 * - Students, Teachers, and HODs only see their own gender's section + public/combined MALE & FEMALE.
 */
export function canViewSection(
  section: AcademySection,
  userGender: string | undefined,
  isAdminOrCoAdmin: boolean
): boolean {
  if (isAdminOrCoAdmin) return true;
  if (section === 'MALE & FEMALE') return true;
  const normalized = (userGender || 'Male').trim().toLowerCase();
  if (normalized === 'female') {
    return section === 'FEMALE';
  }
  return section === 'MALE';
}
