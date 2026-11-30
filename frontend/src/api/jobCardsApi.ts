import { http } from './http';

export interface JobCardRequest {
  customerId: number;
  vehicleRegNo: string;
  vehicleMake: string;
  vehicleModel: string;
  notes?: string;
  // We will add serviceIds later when we hook up the ServicePicker
}

export interface JobCard {
  id: number;
  customerId: number;
  vehicleRegNo: string;
  vehicleMake: string;
  vehicleModel: string;
  status: string;
  notes: string;
  createdAt: string;
}

export async function fetchJobCards(): Promise<JobCard[]> {
  const response = await http.get<JobCard[]>('/job-cards');
  return response.data;
}

export async function createJobCard(payload: JobCardRequest): Promise<JobCard> {
  const response = await http.post<JobCard>('/job-cards', payload);
  return response.data;
}